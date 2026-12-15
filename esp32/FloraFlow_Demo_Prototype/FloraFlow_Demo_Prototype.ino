/**
 * =============================================================================
 * FloraFlow: Scaled-Down Bench Demo Prototype Firmware
 * =============================================================================
 * 
 * Hardware Setup:
 * - ESP32 NodeMCU-32S / DevKit V1
 * - Pin D16 (GPIO 16) : 5V Relay Module 'IN' (Controls 12V Water Pump)
 * - Pin D34 (GPIO 34) : Capacitive Soil Moisture Sensor v1.2 'AOUT'
 * - Power: 12V 2A Adapter -> LM2596 Buck (Adjusted to 5.0V) -> ESP32 VIN & Relay VCC
 * - Sensor Power: ESP32 3V3 & GND -> Moisture Sensor VCC & GND
 * 
 * Features:
 * 1. Closed-loop autonomous watering based on calibrated soil moisture.
 * 2. Real-time serial monitor reporting with interactive CLI commands.
 * 3. SoftAP ("FloraFlow-Setup") & WebSockets (ws://192.168.4.1/ws) for Android App.
 * 4. Failsafe timer limits to protect the 12V pump from dry-run and overwatering.
 * 
 * =============================================================================
 */

#include <Arduino.h>
#include <WiFi.h>
#include <WebSocketsServer.h>
#include <ArduinoJson.h>

// =============================================================================
// 1. PIN DEFINITIONS & RELAY POLARITY
// =============================================================================

#define PIN_PUMP_RELAY        16   // D16: Connected to Relay Module 'IN' pin
#define PIN_SOIL_MOISTURE     34   // D34: Connected to Capacitive Sensor 'AOUT' (ADC1_CH6)

// Relay Polarity: true = Active LOW (standard optocoupler), false = Active HIGH
bool relayActiveLow = true;

// Built-in status LED (typically GPIO 2 on most ESP32 boards)
#define PIN_STATUS_LED        2

/**
 * Apply hardware pin state to Relay with 3.3V-to-5V optocoupler protection.
 * When turning OFF on an Active-LOW module, setting the pin to INPUT (Hi-Z)
 * completely eliminates the 5.0V - 3.3V = 1.7V leakage current that keeps
 * standard 5V optocouplers conducting!
 */
void applyRelayHardware(bool turnOn) {
    if (turnOn) {
        pinMode(PIN_PUMP_RELAY, OUTPUT);
        digitalWrite(PIN_PUMP_RELAY, relayActiveLow ? LOW : HIGH);
        digitalWrite(PIN_STATUS_LED, HIGH);
    } else {
        if (relayActiveLow) {
            pinMode(PIN_PUMP_RELAY, INPUT); // Hi-Z open circuit, guarantees optocoupler cuts off
            digitalWrite(PIN_PUMP_RELAY, HIGH);
        } else {
            pinMode(PIN_PUMP_RELAY, OUTPUT);
            digitalWrite(PIN_PUMP_RELAY, LOW);
        }
        digitalWrite(PIN_STATUS_LED, LOW);
    }
}

// =============================================================================
// 2. SENSOR CALIBRATION & CONTROL THRESHOLDS
// =============================================================================

// Capacitive / Resistive Moisture Sensor Calibration (12-bit ADC: 0 - 4095)
// Bench-calibrated values: Dry Air = 4095, Water Soaked = 50
int adcDryAir           = 4095;  // Raw ADC count in dry air (0% moisture)
int adcSubmerged        = 50;    // Raw ADC count submerged in water (100% moisture)

// Closed-Loop Irrigation Setpoints (Percentages) - Dynamic per Crop Profile
float autoDryTrigger          = 38.0f; // Start watering if moisture drops below this %
float autoSatisfied           = 58.0f; // Target moisture level %

// Safety & Timing Parameters
#define PUMP_BURST_MS         3000     // Run pump for 3 seconds per pulse in cooldown mode
#define MAX_AUTO_CONTINUOUS_MS 60000   // Hard emergency cutoff for continuous watering (60 seconds max)
#define POST_WATER_SOAK_MS    12000    // Wait 12s after pumping to let water soak to sensor
uint32_t pumpCooldownMs       = 0;     // Delay between autonomous cycles in ms (default: 0s / 0ms)

// Autonomous Irrigation Tracking
bool isAutoWatering           = false;
bool safetyPauseActive        = false; // Enforces POST_WATER_SOAK_MS pause after 60s continuous cutoff
uint32_t autoWateringStartTime = 0;
String activeProfileId        = "demo";

// Number of oversampled ADC readings for noise filtering
#define ADC_SAMPLE_COUNT      32

// =============================================================================
// 3. NETWORK & WEBSOCKET CONFIGURATION (FLORAFLOW APP COMPATIBLE)
// =============================================================================

const char* WIFI_SSID     = "FloraFlow-Setup";
const char* WIFI_PASSWORD = "floraflow123";
const IPAddress AP_IP(192, 168, 4, 1);
const IPAddress AP_GATEWAY(192, 168, 4, 1);
const IPAddress AP_SUBNET(255, 255, 255, 0);

WebSocketsServer webSocket(80);

// =============================================================================
// 4. SYSTEM STATE VARIABLES
// =============================================================================

bool autoModeEnabled = true;
bool pumpIsActive = false;
uint32_t pumpStartTime = 0;
uint32_t pumpDurationTarget = 0;
uint32_t lastWateringTime = 0;
uint32_t lastTelemetryBroadcast = 0;
uint32_t lastSerialLog = 0;

float currentMoisturePercent = 0.0f;
int rawMoistureAdc = 0;
float totalLitersPumped = 0.0f;
float currentBoardTemperature = 0.0f;

// Estimated pump flow rate for 12V submersible/diaphragm pump (~1.2 Liters/min = 20 mL/s)
#define PUMP_FLOW_RATE_ML_PER_SEC 20.0f

// =============================================================================
// 5. HELPER FUNCTIONS: SENSING & ACTUATION
// =============================================================================

uint8_t activeMoisturePin = PIN_SOIL_MOISTURE; // Default D34 (GPIO 34)

// Multi-pin live debug readings
int debugAdc34 = 0;
int debugAdc35 = 0;
int debugAdc32 = 0;
int debugAdc33 = 0;

/**
 * Read the ESP32 on-chip internal temperature sensor with exponential smoothing.
 */
float readBoardTemperature() {
    float t = temperatureRead();
    if (!isnan(t) && t > 0.0f && t < 100.0f) {
        if (currentBoardTemperature <= 0.0f) {
            currentBoardTemperature = t;
        } else {
            currentBoardTemperature = (currentBoardTemperature * 0.85f) + (t * 0.15f);
        }
    }
    return currentBoardTemperature;
}

/**
 * Take multiple ADC samples with trimmed median filtering to eliminate electrical noise.
 */
int readFilteredMoistureAdc() {
    // Read all candidate pins for diagnostic visibility
    debugAdc34 = analogRead(34);
    debugAdc35 = analogRead(35);
    debugAdc32 = analogRead(32);
    debugAdc33 = analogRead(33);

    int samples[ADC_SAMPLE_COUNT];
    for (int i = 0; i < ADC_SAMPLE_COUNT; i++) {
        samples[i] = analogRead(activeMoisturePin);
        delayMicroseconds(150);
    }

    // Simple bubble sort for median
    for (int i = 0; i < ADC_SAMPLE_COUNT - 1; i++) {
        for (int j = 0; j < ADC_SAMPLE_COUNT - i - 1; j++) {
            if (samples[j] > samples[j + 1]) {
                int temp = samples[j];
                samples[j] = samples[j + 1];
                samples[j + 1] = temp;
            }
        }
    }

    // Average the middle 50% of sorted samples
    long sum = 0;
    int startIdx = ADC_SAMPLE_COUNT / 4;
    int endIdx = (3 * ADC_SAMPLE_COUNT) / 4;
    int count = endIdx - startIdx;
    for (int i = startIdx; i < endIdx; i++) {
        sum += samples[i];
    }
    return (int)(sum / count);
}

/**
 * Convert raw ADC reading to calibrated Moisture Percentage (0.0% - 100.0%)
 */
float calculateMoisturePercent(int adc) {
    if (adc >= adcDryAir) return 0.0f;
    if (adc <= adcSubmerged) return 100.0f;
    if (adcDryAir <= adcSubmerged) return 0.0f;
    
    // Inverted mapping: Higher ADC = Drier soil, Lower ADC = Wetter soil
    float percent = ((float)(adcDryAir - adc) / (float)(adcDryAir - adcSubmerged)) * 100.0f;
    return constrain(percent, 0.0f, 100.0f);
}

/**
 * Start the 12V pump via the Relay module with a safety timeout.
 */
void startPump(uint32_t durationMs) {
    durationMs = constrain(durationMs, 500, 900000);
    pumpIsActive = true;
    pumpStartTime = millis();
    pumpDurationTarget = durationMs;

    applyRelayHardware(true);

    Serial.printf("\n>>> [PUMP ON] 12V Pump energized on D16 for %lu ms (Polarity: %s) <<<\n",
                  (unsigned long)durationMs, relayActiveLow ? "Active-LOW" : "Active-HIGH");
}

/**
 * Stop the 12V pump immediately.
 */
void stopPump() {
    uint32_t ranForMs = pumpIsActive ? (millis() - pumpStartTime) : 0;
    pumpIsActive = false;
    isAutoWatering = false;
    applyRelayHardware(false);
    lastWateringTime = millis();

    if (ranForMs > 0) {
        float litersDelivered = (ranForMs / 1000.0f) * (PUMP_FLOW_RATE_ML_PER_SEC / 1000.0f);
        totalLitersPumped += litersDelivered;
        Serial.printf(">>> [PUMP OFF] Pump stopped after %lu ms (Delivered ~%.2f L) <<<\n\n", (unsigned long)ranForMs, litersDelivered);
    } else {
        Serial.println(">>> [PUMP OFF] Relay forced OFF. <<<");
    }
}

// =============================================================================
// 6. WEBSOCKET & TELEMETRY HANDLING
// =============================================================================

/**
 * Broadcast current telemetry to connected mobile apps in JSON format.
 */
void broadcastTelemetry() {
    float boardTemp = readBoardTemperature();
    JsonDocument doc;
    doc["moisture"] = (int)(currentMoisturePercent * 10) / 10.0f;
    doc["ph"] = 6.4f;                 // Standard optimal demo value
    doc["temperature"] = (int)(boardTemp * 10) / 10.0f;
    doc["waterValveOpen"] = pumpIsActive;
    doc["fertValveOpen"] = false;
    doc["phValveOpen"] = false;
    doc["isPurging"] = false;
    doc["waterLevelOk"] = true;
    doc["npkLevelOk"] = true;
    doc["phBufferLevelOk"] = true;
    doc["batteryVoltage"] = 12.0f;
    doc["batteryPercent"] = 100;
    // Transmit raw ADC count in totalLitersSaved AND mirror to ec field for instant visibility
    doc["totalLitersSaved"] = (float)rawMoistureAdc;
    doc["ec"] = (float)rawMoistureAdc / 1000.0f; // Shows raw ADC / 1000 live on Soil EC gauge
    doc["rawAdc"] = rawMoistureAdc;
    doc["autoModeEnabled"] = autoModeEnabled;
    doc["adcDryAir"] = adcDryAir;
    doc["adcSubmerged"] = adcSubmerged;
    doc["cooldownSeconds"] = (int)(pumpCooldownMs / 1000);
    doc["autoDryTrigger"] = autoDryTrigger;
    doc["autoSatisfied"] = autoSatisfied;
    doc["isAutoWatering"] = isAutoWatering;
    doc["activeProfileId"] = activeProfileId;
    doc["timestamp"] = (uint64_t)millis();

    String jsonStr;
    serializeJson(doc, jsonStr);
    webSocket.broadcastTXT(jsonStr);
}

/**
 * Process incoming WebSocket JSON commands from the FloraFlow Android app.
 */
void handleWebSocketEvent(uint8_t num, WStype_t type, uint8_t * payload, size_t length) {
    if (type == WStype_TEXT) {
        JsonDocument doc;
        DeserializationError err = deserializeJson(doc, payload, length);
        if (err) return;

        const char* cmd = doc["cmd"] | "";
        Serial.printf("[App Command Received] cmd: %s\n", cmd);

        if (strcmp(cmd, "TRIGGER_WATER") == 0) {
            autoModeEnabled = false; // Manual action overrides and disables auto mode
            isAutoWatering = false;
            uint32_t duration = doc["durationMs"] | 3000;
            startPump(duration);
            broadcastTelemetry();
        } else if (strcmp(cmd, "PUMP_ON") == 0 || strcmp(cmd, "RELAY_ON") == 0) {
            autoModeEnabled = false; // Manual action overrides and disables auto mode
            isAutoWatering = false;
            startPump(900000); // 15-minute continuous run with hardware safety timeout
            broadcastTelemetry();
            Serial.println("[MANUAL OVERRIDE] Relay turned ON. Auto mode DISABLED.");
        } else if (strcmp(cmd, "PUMP_OFF") == 0 || strcmp(cmd, "RELAY_OFF") == 0 || strcmp(cmd, "EMERGENCY_STOP") == 0) {
            autoModeEnabled = false; // Manual action overrides and disables auto mode
            isAutoWatering = false;
            stopPump();
            broadcastTelemetry();
            Serial.println("[MANUAL OVERRIDE] Relay turned OFF. Auto mode DISABLED.");
        } else if (strcmp(cmd, "SET_RELAY_POLARITY") == 0) {
            relayActiveLow = doc["activeLow"] | true;
            applyRelayHardware(pumpIsActive);
            broadcastTelemetry();
            Serial.printf("[POLARITY CHANGED] Relay polarity set to %s\n", relayActiveLow ? "Active-LOW" : "Active-HIGH");
        } else if (strcmp(cmd, "SET_AUTO_MODE") == 0) {
            autoModeEnabled = doc["enabled"] | true;
            safetyPauseActive = false;
            if (autoModeEnabled) {
                lastWateringTime = 0; // Immediate check on enable without cooldown wait
            } else {
                if (isAutoWatering || pumpIsActive) {
                    stopPump();
                }
            }
            broadcastTelemetry();
            Serial.printf("[AUTO MODE] Changed to %s via app (lastWateringTime reset)\n", autoModeEnabled ? "ENABLED" : "DISABLED");
        } else if (strcmp(cmd, "CALIBRATE_SENSOR") == 0) {
            const char* mode = doc["mode"] | "";
            if (strcmp(mode, "wet") == 0) {
                if (doc["value"].is<int>()) {
                    adcSubmerged = constrain(doc["value"].as<int>(), 0, 4095);
                } else {
                    adcSubmerged = rawMoistureAdc;
                }
                broadcastTelemetry();
                Serial.printf("[CALIBRATION] 100%% Wet Point Set via App: %d\n", adcSubmerged);
            } else if (strcmp(mode, "dry") == 0) {
                if (doc["value"].is<int>()) {
                    adcDryAir = constrain(doc["value"].as<int>(), 0, 4095);
                } else {
                    adcDryAir = rawMoistureAdc;
                }
                broadcastTelemetry();
                Serial.printf("[CALIBRATION] 0%% Dry Point Set via App: %d\n", adcDryAir);
            } else if (strcmp(mode, "manual") == 0 || strcmp(mode, "set") == 0) {
                if (doc["dry"].is<int>()) adcDryAir = constrain(doc["dry"].as<int>(), 0, 4095);
                if (doc["wet"].is<int>()) adcSubmerged = constrain(doc["wet"].as<int>(), 0, 4095);
                broadcastTelemetry();
                Serial.printf("[CALIBRATION] Manual Set via App: Dry=%d, Wet=%d\n", adcDryAir, adcSubmerged);
            }
        } else if (strcmp(cmd, "SET_CROP_PROFILE") == 0) {
            const char* profile = doc["profileId"] | "demo";
            activeProfileId = profile;
            if (doc["minMoisture"].is<float>()) {
                autoDryTrigger = doc["minMoisture"].as<float>();
            }
            if (doc["maxMoisture"].is<float>()) {
                autoSatisfied = doc["maxMoisture"].as<float>();
            }
            if (autoSatisfied <= autoDryTrigger) {
                autoSatisfied = autoDryTrigger + 5.0f;
            }
            safetyPauseActive = false;
            lastWateringTime = 0; // Immediate check under new profile
            broadcastTelemetry();
            Serial.printf("[Profile Changed] Loaded: %s (Dry Trigger: %.1f%%, Target Sat: %.1f%%)\n",
                          activeProfileId.c_str(), autoDryTrigger, autoSatisfied);
        } else if (strcmp(cmd, "SET_COOLDOWN") == 0 || strcmp(cmd, "SET_AUTO_COOLDOWN") == 0) {
            uint32_t sec = doc["cooldownSeconds"] | (doc["seconds"] | 0);
            pumpCooldownMs = sec * 1000;
            safetyPauseActive = false;
            lastWateringTime = 0; // Reset timer so new cooldown applies immediately
            broadcastTelemetry();
            Serial.printf("[COOLDOWN CHANGED] Autonomous irrigation cooldown set to %lu s (%lu ms)\n",
                          (unsigned long)sec, (unsigned long)pumpCooldownMs);
        }
    } else if (type == WStype_CONNECTED) {
        Serial.printf("[WebSocket Client #%u Connected]\n", num);
    } else if (type == WStype_DISCONNECTED) {
        Serial.printf("[WebSocket Client #%u Disconnected]\n", num);
    }
}

// =============================================================================
// 7. SERIAL COMMAND INTERFACE
// =============================================================================

void handleSerialCommands() {
    if (Serial.available() > 0) {
        String input = Serial.readStringUntil('\n');
        input.trim();
        input.toLowerCase();

        if (input == "w" || input == "water") {
            autoModeEnabled = false;
            Serial.println("Manual trigger: Running pump for 3s (Auto mode disabled)...");
            startPump(3000);
            broadcastTelemetry();
        } else if (input == "on" || input == "pump on") {
            autoModeEnabled = false;
            Serial.println("Manual override: Turning pump ON (Auto mode disabled)...");
            startPump(900000);
            broadcastTelemetry();
        } else if (input == "off" || input == "pump off" || input == "s" || input == "stop") {
            autoModeEnabled = false;
            Serial.println("Manual override: Shutting off pump (Auto mode disabled)...");
            stopPump();
            broadcastTelemetry();
        } else if (input == "invert" || input == "polarity") {
            relayActiveLow = !relayActiveLow;
            applyRelayHardware(pumpIsActive);
            Serial.printf(">>> Relay polarity toggled to: %s <<<\n", relayActiveLow ? "Active-LOW" : "Active-HIGH");
        } else if (input == "auto on") {
            autoModeEnabled = true;
            safetyPauseActive = false;
            lastWateringTime = 0; // Immediate check on enable
            broadcastTelemetry();
            Serial.println(">>> Closed-Loop Automatic Mode: ENABLED <<<");
        } else if (input == "auto off") {
            autoModeEnabled = false;
            if (isAutoWatering || pumpIsActive) {
                stopPump();
            }
            broadcastTelemetry();
            Serial.println(">>> Closed-Loop Automatic Mode: DISABLED (Manual Only) <<<");
        } else if (input.startsWith("pin ")) {
            int newPin = input.substring(4).toInt();
            if (newPin > 0) {
                activeMoisturePin = newPin;
                Serial.printf(">>> Active Moisture Pin changed to GPIO %d <<<\n", activeMoisturePin);
            }
        } else if (input == "wet" || input == "cal wet") {
            adcSubmerged = rawMoistureAdc;
            Serial.printf(">>> [CALIBRATED 100%% WET] adcSubmerged set to %d <<<\n", adcSubmerged);
        } else if (input == "dry" || input == "cal dry") {
            adcDryAir = rawMoistureAdc;
            Serial.printf(">>> [CALIBRATED 0%% DRY] adcDryAir set to %d <<<\n", adcDryAir);
        } else if (input == "cal" || input == "c") {
            Serial.println("\n--- SENSOR CALIBRATION LIVE MONITOR ---");
            Serial.printf("Active Pin: GPIO %d\n", activeMoisturePin);
            Serial.printf("Current Raw ADC: %d\n", rawMoistureAdc);
            Serial.printf("Current Moisture: %.1f %%\n", currentMoisturePercent);
            Serial.printf("Board Temperature: %.1f °C\n", currentBoardTemperature);
            Serial.printf("Calibrated Range: Dry(0%%)=%d | Submerged(100%%)=%d\n", adcDryAir, adcSubmerged);
            Serial.printf("Auto Mode: %s | Dry Trigger: %.1f%% | Target Sat: %.1f%% | Cooldown: %lu s\n",
                          autoModeEnabled ? "ENABLED" : "DISABLED", autoDryTrigger, autoSatisfied, (unsigned long)(pumpCooldownMs / 1000));
            Serial.printf("All Pins -> D34: %d | D35: %d | D32: %d | D33: %d\n",
                          debugAdc34, debugAdc35, debugAdc32, debugAdc33);
            Serial.println("Commands: 'wet' sets 100% point, 'dry' sets 0% point");
            Serial.println("---------------------------------------\n");
        } else if (input == "help" || input == "?") {
            Serial.println("\nAvailable Serial Commands:");
            Serial.println("  w         : Trigger 3-second watering burst");
            Serial.println("  s         : Stop pump immediately (Emergency Stop)");
            Serial.println("  auto on   : Turn on automatic soil moisture control");
            Serial.println("  auto off  : Turn off automatic mode (manual only)");
            Serial.println("  wet       : Save current ADC as 100% Submerged calibration");
            Serial.println("  dry       : Save current ADC as 0% Dry Air calibration");
            Serial.println("  c / cal   : View current calibration and readings");
            Serial.println("  pin <num> : Change active pin (e.g. 'pin 34', 'pin 32')\n");
        }
    }
}

// =============================================================================
// 8. SETUP & MAIN LOOP
// =============================================================================

void setup() {
    Serial.begin(115200);
    delay(500);

    Serial.println("\n=======================================================");
    Serial.println("  FLORAFLOW: BENCH DEMO PROTOTYPE INITIALIZING         ");
    Serial.println("=======================================================");

    // Initialize Pin Directions
    pinMode(PIN_STATUS_LED, OUTPUT);
    digitalWrite(PIN_STATUS_LED, LOW);
    applyRelayHardware(false); // Ensure pump relay is strictly OFF at startup

    // Analog Input Pins Setup (ADC1 channels: D34, D35, D32, D33, VP/36, VN/39)
    const int candidatePins[] = {34, 35, 32, 33, 36, 39};
    for (int p : candidatePins) {
        pinMode(p, INPUT);
        analogSetPinAttenuation(p, ADC_11db);
    }

    // ADC Resolution: 12-bit (0 - 4095)
    analogReadResolution(12);
    analogSetAttenuation(ADC_11db);

    // Initialize Wi-Fi Access Point
    Serial.print("Starting Wi-Fi Access Point: ");
    Serial.println(WIFI_SSID);
    WiFi.mode(WIFI_AP);
    WiFi.softAPConfig(AP_IP, AP_GATEWAY, AP_SUBNET);
    WiFi.softAP(WIFI_SSID, WIFI_PASSWORD);

    Serial.print("Access Point Ready! Connect to 'FloraFlow-Setup' (Password: floraflow123)\n");
    Serial.print("Local Server IP: ");
    Serial.println(WiFi.softAPIP());

    // Initialize WebSocket Server on Port 80
    webSocket.begin();
    webSocket.onEvent(handleWebSocketEvent);
    Serial.println("WebSocket Server active on ws://192.168.4.1/ws (Port 80)");

    Serial.println("\nSetup Complete! Ready for Closed-Loop Demo.");
    Serial.println("Type 'help' in the Serial Monitor for command options.\n");

    readBoardTemperature(); // Seed initial internal temperature reading
}

void loop() {
    uint32_t now = millis();

    // 1. Maintain WebSocket Connections & Commands
    webSocket.loop();

    // 2. Read Soil Moisture Sensor every 200ms
    rawMoistureAdc = readFilteredMoistureAdc();
    currentMoisturePercent = calculateMoisturePercent(rawMoistureAdc);

    // 3. Handle Active Pump Safety & Timer Expiration
    now = millis();
    if (pumpIsActive && pumpDurationTarget > 0) {
        if (now >= pumpStartTime && (now - pumpStartTime >= pumpDurationTarget)) {
            bool hitContinuousSafetyLimit = isAutoWatering && (pumpCooldownMs == 0);
            Serial.println(hitContinuousSafetyLimit
                ? "[AUTO SAFETY] Continuous watering reached 60s safety limit. Pausing before retry."
                : "[PUMP TIMEOUT] Duration target reached.");
            stopPump();
            if (hitContinuousSafetyLimit) {
                safetyPauseActive = true;
            }
        }
    }

    // 4. Closed-Loop Autonomous Watering Logic
    if (autoModeEnabled) {
        if (!pumpIsActive) {
            if (safetyPauseActive) {
                if (now - lastWateringTime >= POST_WATER_SOAK_MS) {
                    safetyPauseActive = false;
                }
            }

            // Check if soil needs water and cooldown (or post-cutoff safety pause) has elapsed
            bool cooldownPassed = !safetyPauseActive &&
                                  ((pumpCooldownMs == 0) || (lastWateringTime == 0) || (now - lastWateringTime >= pumpCooldownMs));
            bool needsWater = (currentMoisturePercent < autoDryTrigger);

            if (needsWater && cooldownPassed) {
                isAutoWatering = true;
                autoWateringStartTime = now;

                if (pumpCooldownMs == 0) {
                    // Continuous mode: Energize relay continuously without dropping until satisfied or 60s cutoff
                    Serial.printf("[AUTO TRIGGER] Continuous mode: Soil dry (%.1f%% < %.1f%%). Energizing pump until %.1f%%\n",
                                  currentMoisturePercent, autoDryTrigger, autoSatisfied);
                    startPump(MAX_AUTO_CONTINUOUS_MS);
                } else {
                    // Pulse mode: Run pump for 3s burst, then enforce cooldown
                    Serial.printf("[AUTO TRIGGER] Pulse mode: Soil dry (%.1f%% < %.1f%%). Starting %d ms pulse\n",
                                  currentMoisturePercent, autoDryTrigger, PUMP_BURST_MS);
                    startPump(PUMP_BURST_MS);
                }
            }
        } else if (isAutoWatering && pumpCooldownMs == 0) {
            // Actively running in continuous autonomous mode
            if (currentMoisturePercent >= autoSatisfied) {
                Serial.printf("[AUTO COMPLETE] Soil satisfied (%.1f%% >= %.1f%%). Stopping continuous pump.\n",
                              currentMoisturePercent, autoSatisfied);
                stopPump();
            } else if (now - autoWateringStartTime >= MAX_AUTO_CONTINUOUS_MS) {
                Serial.println("[AUTO SAFETY] Continuous watering reached 60s safety limit. Pausing before retry.");
                stopPump();
                safetyPauseActive = true; // Enforce POST_WATER_SOAK_MS pause before retry
            }
        }
    }

    // 5. Broadcast Telemetry to Mobile App every 1000ms (1 Hz)
    if (now - lastTelemetryBroadcast >= 1000) {
        lastTelemetryBroadcast = now;
        broadcastTelemetry();
    }

    // 6. Print Serial Monitor Status Log every 1500ms
    if (now - lastSerialLog >= 1500) {
        lastSerialLog = now;
        Serial.printf("[STATUS] Moisture: %5.1f%% (Active D%d: %4d) | Temp: %.1f°C | D34=%4d, D35=%4d, D32=%4d, D33=%4d | Pump: %s | Auto: %s (Trigger: %.1f%%, Sat: %.1f%%, CD: %lus)\n",
                      currentMoisturePercent,
                      activeMoisturePin,
                      rawMoistureAdc,
                      currentBoardTemperature,
                      debugAdc34, debugAdc35, debugAdc32, debugAdc33,
                      pumpIsActive ? "ON" : "OFF",
                      autoModeEnabled ? "ON" : "OFF",
                      autoDryTrigger, autoSatisfied, (unsigned long)(pumpCooldownMs / 1000));
    }

    // 7. Check for Interactive Serial Monitor Commands
    handleSerialCommands();

    delay(20); // Small cooperative yield to the ESP32 scheduler
}
