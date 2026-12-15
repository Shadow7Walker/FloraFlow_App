#include <Arduino.h>
#include "Config.h"
#include "Sensors.h"
#include "Actuators.h"
#include "FloraNetwork.h"

// =============================================================================
// FLORA-FLOW ESP32 FREERTOS DUAL-CORE FIRMWARE
// =============================================================================

static SemaphoreHandle_t telemetryMutex = NULL;
static SoilTelemetryData sharedTelemetry;

// --- CORE 0: Real-Time Sensor Acquisition & Actuator State Machine (50ms Loop) ---
void vSensorActuatorTask(void *pvParameters) {
    TickType_t xLastWakeTime = xTaskGetTickCount();
    const TickType_t xFrequency = pdMS_TO_TICKS(50);

    Serial.println("[Core 0] Sensor & Actuator Task active on Core 0.");

    for (;;) {
        // 1. Oversampled ADC and Sensor Filtering
        sensors.update();

        // 2. Non-blocking Actuator State Machine & Safety Watchdog
        actuators.update();

        // 3. Assemble Snapshot into Thread-Safe Shared State
        if (xSemaphoreTake(telemetryMutex, pdMS_TO_TICKS(10)) == pdTRUE) {
            sharedTelemetry.moisture = sensors.readMoisture();
            sharedTelemetry.ph = sensors.readPh();
            sharedTelemetry.ec = sensors.readEc();
            sharedTelemetry.batteryVoltage = sensors.readBatteryVoltage();
            sharedTelemetry.batteryPercent = sensors.calculateBatteryPercent(sharedTelemetry.batteryVoltage);

            sharedTelemetry.waterLevelOk = sensors.isWaterLevelOk();
            sharedTelemetry.npkLevelOk = sensors.isNpkLevelOk();
            sharedTelemetry.phBufferLevelOk = sensors.isPhBufferLevelOk();

            sharedTelemetry.waterValveOpen = actuators.isWaterValveOpen();
            sharedTelemetry.fertValveOpen = actuators.isFertValveOpen();
            sharedTelemetry.phValveOpen = actuators.isPhValveOpen();
            sharedTelemetry.isPurging = actuators.isPurging();

            sharedTelemetry.totalLitersSaved = floraNetwork.getTotalLitersSaved();
            sharedTelemetry.timestamp = (uint64_t)millis();
            sharedTelemetry.isOnline = true;

            xSemaphoreGive(telemetryMutex);
        }

        vTaskDelayUntil(&xLastWakeTime, xFrequency);
    }
}

// --- CORE 1: Wi-Fi SoftAP, WebSockets & JSON Telemetry Stream ---
void vNetworkTask(void *pvParameters) {
    Serial.println("[Core 1] Network & WebSocket Task active on Core 1.");

    uint32_t lastBroadcast = 0;

    for (;;) {
        // 1. Maintain WebSocket Connections & Handle Incoming Commands
        floraNetwork.loop();

        // 2. Stream JSON Telemetry at 1 Hz (1000ms)
        uint32_t now = millis();
        if (now - lastBroadcast >= TELEMETRY_INTERVAL_MS) {
            lastBroadcast = now;

            SoilTelemetryData snapshot;
            if (xSemaphoreTake(telemetryMutex, pdMS_TO_TICKS(20)) == pdTRUE) {
                snapshot = sharedTelemetry;
                xSemaphoreGive(telemetryMutex);

                floraNetwork.broadcastTelemetry(snapshot);
            }
        }

        vTaskDelay(pdMS_TO_TICKS(5)); // Cooperative yield to network stack
    }
}

// --- SYSTEM INITIALIZATION ---
void setup() {
    Serial.begin(115200);
    delay(500);

    Serial.println("\n=======================================================");
    Serial.println("  FLORA-FLOW: Urban Balcony Precision Fertigation");
    Serial.println("  ESP32-WROOM-32D Dual-Core FreeRTOS Firmware v1.0.0");
    Serial.println("=======================================================");

    telemetryMutex = xSemaphoreCreateMutex();

    // Initialize Subsystems
    sensors.begin();
    actuators.begin();
    floraNetwork.begin();

    // Spawn Core 0 Task: Deterministic Sensor Sampling & Actuator Control
    xTaskCreatePinnedToCore(
        vSensorActuatorTask,
        "SensorActuator",
        4096,
        NULL,
        2,  // Higher Priority
        NULL,
        0   // Core 0
    );

    // Spawn Core 1 Task: Wi-Fi Stack, WebSockets & JSON Telemetry
    xTaskCreatePinnedToCore(
        vNetworkTask,
        "NetworkTask",
        8192,
        NULL,
        1,  // Priority 1
        NULL,
        1   // Core 1
    );

    Serial.println("[System] Boot Sequence Complete. FreeRTOS Schedulers Running.");
}

void loop() {
    // Delete setup/loop task to free memory; FreeRTOS tasks run continuously
    vTaskDelete(NULL);
}
