#ifndef SENSORS_H
#define SENSORS_H

#include <Arduino.h>
#include "Config.h"

struct SoilTelemetryData {
    float moisture;           // % (0.0 to 100.0)
    float ph;                 // pH units (0.0 to 14.0)
    float ec;                 // mS/cm (0.2 to 4.0)
    float temperature;        // Deg C
    bool waterValveOpen;
    bool fertValveOpen;
    bool phValveOpen;
    bool isPurging;
    bool waterLevelOk;
    bool npkLevelOk;
    bool phBufferLevelOk;
    float batteryVoltage;     // Volts (3.2 - 4.2V)
    int batteryPercent;       // % (0 - 100)
    int rssi;                 // dBm
    float totalLitersSaved;   // Liters saved vs surface sprinkler
    char activeProfileId[24]; // e.g. "tomato", "basil", etc.
    uint64_t timestamp;       // Milliseconds
    bool isOnline;            // Validated sensor hardware
};

class SensorManager {
public:
    SensorManager();
    void begin();
    void update();
    
    float readMoisture();
    float readPh();
    float readEc();
    float readBatteryVoltage();
    int calculateBatteryPercent(float voltage);

    bool isWaterLevelOk();
    bool isNpkLevelOk();
    bool isPhBufferLevelOk();
    float getAccumulatedFlowLiters();
    void resetFlowAccumulator();

    static void IRAM_ATTR onFlowPulse();

private:
    uint16_t readOversampledADC(uint8_t pin, uint8_t samples = 32);
    static volatile uint32_t flowPulseCount;
    static portMUX_TYPE flowMux;

    float _filteredMoisture;
    float _filteredPh;
    float _filteredEc;
    float _filteredBattery;
};

extern SensorManager sensors;

#endif // SENSORS_H
