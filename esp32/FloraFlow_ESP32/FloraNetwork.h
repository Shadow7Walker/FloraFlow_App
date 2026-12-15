#ifndef FLORA_NETWORK_H
#define FLORA_NETWORK_H

#include <Arduino.h>
#include <WiFi.h>
#include <WebSocketsServer.h>
#include <ArduinoJson.h>
#include <Preferences.h>
#include "Config.h"
#include "Sensors.h"

class FloraNetworkManager {
public:
    FloraNetworkManager();
    void begin();
    void loop();

    void broadcastTelemetry(const SoilTelemetryData& data);
    void handleCommand(uint8_t num, const uint8_t* payload, size_t length);

    String getActiveProfileId() const;
    void setActiveProfileId(const char* profileId);

    float getTotalLitersSaved() const;
    void addLitersSaved(float liters);

    int getConnectedClientCount();

private:
    static void webSocketEvent(uint8_t num, WStype_t type, uint8_t* payload, size_t length);

    WebSocketsServer _webSocket;
    Preferences _prefs;

    char _activeProfileId[24];
    float _totalLitersSaved;
    uint32_t _lastBroadcastTime;
};

extern FloraNetworkManager floraNetwork;

#endif // FLORA_NETWORK_H
