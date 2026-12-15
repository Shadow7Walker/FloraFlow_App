#ifndef ACTUATORS_H
#define ACTUATORS_H

#include <Arduino.h>
#include "Config.h"

enum ActuatorState {
    ACTUATOR_IDLE,
    ACTUATOR_WATERING,
    ACTUATOR_FERTILIZING,
    ACTUATOR_BUFFERING,
    ACTUATOR_AUTO_PURGING,
    ACTUATOR_MANUAL_PURGING,
    ACTUATOR_EMERGENCY_STOPPED
};

class ActuatorManager {
public:
    ActuatorManager();
    void begin();
    void update();

    void triggerWater(uint32_t durationMs);
    void triggerFertilizer(uint32_t doseMl, uint32_t autoPurgeMs = AUTO_PURGE_DURATION_MS);
    void triggerBuffer(uint32_t doseMl);
    void triggerManualPurge(uint32_t durationMs = AUTO_PURGE_DURATION_MS);
    void emergencyStop();

    bool isWaterValveOpen() const;
    bool isFertValveOpen() const;
    bool isPhValveOpen() const;
    bool isPurging() const;
    ActuatorState getState() const;

private:
    void setWaterValve(bool open);
    void setFertValve(bool open);
    void setBufferValve(bool open);
    void closeAllValves();

    ActuatorState _state;
    uint32_t _stateStartTime;
    uint32_t _stateDurationMs;
    uint32_t _pendingAutoPurgeMs;

    bool _waterOpen;
    bool _fertOpen;
    bool _bufferOpen;
    bool _purging;
};

extern ActuatorManager actuators;

#endif // ACTUATORS_H
