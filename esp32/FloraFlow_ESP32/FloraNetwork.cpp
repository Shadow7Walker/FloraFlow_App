#include "FloraNetwork.h"
#include "Actuators.h"

FloraNetworkManager floraNetwork;

FloraNetworkManager::FloraNetworkManager()
    : _webSocket(WEBSOCKET_PORT),
      _totalLitersSaved(184.5f),
      _lastBroadcastTime(0) {
    strncpy(_activeProfileId, "tomato", sizeof(_activeProfileId));
}

void FloraNetworkManager::webSocketEvent(uint8_t num, WStype_t type, uint8_t* payload, size_t length) {
    switch (type) {
        case WStype_DISCONNECTED:
            Serial.printf("[WebSocket] Client #%u disconnected\n", num);
            break;
        case WStype_CONNECTED: {
            IPAddress ip = floraNetwork._webSocket.remoteIP(num);
            Serial.printf("[WebSocket] Client #%u connected from %d.%d.%d.%d\n", num, ip[0], ip[1], ip[2], ip[3]);
            break;
        }
        case WStype_TEXT:
            floraNetwork.handleCommand(num, payload, length);
            break;
        default:
            break;
    }
}

void FloraNetworkManager::begin() {
    // 1. Initialize NVS Preferences
    _prefs.begin("floraflow", false);
    String savedProfile = _prefs.getString("profile", "tomato");
    strncpy(_activeProfileId, savedProfile.c_str(), sizeof(_activeProfileId));
    _totalLitersSaved = _prefs.getFloat("litersSaved", 184.5f);

    // 2. Start Wi-Fi SoftAP
    WiFi.mode(WIFI_AP);
    WiFi.softAPConfig(WIFI_AP_IP, WIFI_AP_GATEWAY, WIFI_AP_SUBNET);
    bool apStarted = WiFi.softAP(WIFI_AP_SSID, WIFI_AP_PASSWORD);

    if (apStarted) {
        Serial.printf("[Wi-Fi] SoftAP active! SSID: '%s' | IP: %s\n", WIFI_AP_SSID, WiFi.softAPIP().toString().c_str());
    } else {
        Serial.println("[Wi-Fi] ERROR: Failed to start SoftAP!");
    }

    // 3. Start WebSockets Server
    _webSocket.begin();
    _webSocket.onEvent(webSocketEvent);
    Serial.printf("[WebSocket] Listening on port %u\n", WEBSOCKET_PORT);
}

void FloraNetworkManager::loop() {
    _webSocket.loop();
}

void FloraNetworkManager::handleCommand(uint8_t num, const uint8_t* payload, size_t length) {
    JsonDocument doc;
    DeserializationError error = deserializeJson(doc, payload, length);

    if (error) {
        Serial.printf("[WebSocket] JSON Deserialization error: %s\n", error.c_str());
        return;
    }

    const char* cmd = doc["cmd"] | "";
    Serial.printf("[Command Received] %s\n", cmd);

    if (strcmp(cmd, "TRIGGER_WATER") == 0) {
        uint32_t durationMs = doc["durationMs"] | 5000;
        actuators.triggerWater(durationMs);
        addLitersSaved(0.35f);
    } else if (strcmp(cmd, "TRIGGER_FERT") == 0) {
        uint32_t doseMl = doc["doseMl"] | 10;
        uint32_t autoPurgeMs = doc["autoPurgeMs"] | AUTO_PURGE_DURATION_MS;
        actuators.triggerFertilizer(doseMl, autoPurgeMs);
        addLitersSaved(0.15f);
    } else if (strcmp(cmd, "TRIGGER_BUFFER") == 0) {
        uint32_t doseMl = doc["doseMl"] | 8;
        actuators.triggerBuffer(doseMl);
    } else if (strcmp(cmd, "TRIGGER_PURGE") == 0) {
        uint32_t durationMs = doc["durationMs"] | AUTO_PURGE_DURATION_MS;
        actuators.triggerManualPurge(durationMs);
    } else if (strcmp(cmd, "EMERGENCY_STOP") == 0) {
        actuators.emergencyStop();
    } else if (strcmp(cmd, "SET_CROP_PROFILE") == 0) {
        const char* profileId = doc["profileId"] | "tomato";
        setActiveProfileId(profileId);
    }
}

void FloraNetworkManager::broadcastTelemetry(const SoilTelemetryData& data) {
    if (_webSocket.connectedClients() == 0) {
        return; // Don't serialize if no clients are connected
    }

    JsonDocument doc;
    doc["moisture"] = (int)(data.moisture * 10) / 10.0f;
    doc["ph"] = (int)(data.ph * 100) / 100.0f;
    doc["ec"] = (int)(data.ec * 100) / 100.0f;
    doc["temperature"] = 26.8f;
    doc["waterValveOpen"] = data.waterValveOpen;
    doc["fertValveOpen"] = data.fertValveOpen;
    doc["phValveOpen"] = data.phValveOpen;
    doc["isPurging"] = data.isPurging;
    doc["waterLevelOk"] = data.waterLevelOk;
    doc["npkLevelOk"] = data.npkLevelOk;
    doc["phBufferLevelOk"] = data.phBufferLevelOk;
    doc["batteryVoltage"] = (int)(data.batteryVoltage * 100) / 100.0f;
    doc["batteryPercent"] = data.batteryPercent;
    doc["rssi"] = -52;
    doc["totalLitersSaved"] = (int)(_totalLitersSaved * 10) / 10.0f;
    doc["activeProfileId"] = _activeProfileId;
    doc["timestamp"] = (uint64_t)millis();

    String jsonString;
    serializeJson(doc, jsonString);
    _webSocket.broadcastTXT(jsonString);
}

String FloraNetworkManager::getActiveProfileId() const {
    return String(_activeProfileId);
}

void FloraNetworkManager::setActiveProfileId(const char* profileId) {
    strncpy(_activeProfileId, profileId, sizeof(_activeProfileId) - 1);
    _activeProfileId[sizeof(_activeProfileId) - 1] = '\0';
    _prefs.putString("profile", _activeProfileId);
    Serial.printf("[NVS] Active crop preset updated to '%s'\n", _activeProfileId);
}

float FloraNetworkManager::getTotalLitersSaved() const {
    return _totalLitersSaved;
}

void FloraNetworkManager::addLitersSaved(float liters) {
    _totalLitersSaved += liters;
    _prefs.putFloat("litersSaved", _totalLitersSaved);
}

int FloraNetworkManager::getConnectedClientCount() {
    return _webSocket.connectedClients();
}
