#include "Actuators.h"

ActuatorManager actuators;

ActuatorManager::ActuatorManager()
    : _state(ACTUATOR_IDLE),
      _stateStartTime(0),
      _stateDurationMs(0),
      _pendingAutoPurgeMs(0),
      _waterOpen(false),
      _fertOpen(false),
      _bufferOpen(false),
      _purging(false) {}

void ActuatorManager::begin() {
    pinMode(PIN_VALVE_WATER, OUTPUT);
    pinMode(PIN_VALVE_FERT, OUTPUT);
    pinMode(PIN_VALVE_BUFFER, OUTPUT);

    closeAllValves();
    _state = ACTUATOR_IDLE;
    Serial.println("[Actuators] 3-Channel Solenoid MOSFETs Initialized (All Closed).");
}

void ActuatorManager::setWaterValve(bool open) {
    digitalWrite(PIN_VALVE_WATER, open ? HIGH : LOW);
    _waterOpen = open;
}

void ActuatorManager::setFertValve(bool open) {
    digitalWrite(PIN_VALVE_FERT, open ? HIGH : LOW);
    _fertOpen = open;
}

void ActuatorManager::setBufferValve(bool open) {
    digitalWrite(PIN_VALVE_BUFFER, open ? HIGH : LOW);
    _bufferOpen = open;
}

void ActuatorManager::closeAllValves() {
    setWaterValve(false);
    setFertValve(false);
    setBufferValve(false);
    _purging = false;
}

void ActuatorManager::triggerWater(uint32_t durationMs) {
    closeAllValves();
    durationMs = constrain(durationMs, 500, MAX_VALVE_TIMEOUT_MS);
    _state = ACTUATOR_WATERING;
    _stateStartTime = millis();
    _stateDurationMs = durationMs;
    _pendingAutoPurgeMs = 0;
    setWaterValve(true);
    Serial.printf("[Actuators] Valve 1 (Water) OPEN for %u ms\n", durationMs);
}

void ActuatorManager::triggerFertilizer(uint32_t doseMl, uint32_t autoPurgeMs) {
    closeAllValves();
    uint32_t durationMs = (uint32_t)(((float)doseMl / SEEPAGE_RATE_ML_PER_S) * 1000.0f);
    durationMs = constrain(durationMs, 1000, 30000);
    _state = ACTUATOR_FERTILIZING;
    _stateStartTime = millis();
    _stateDurationMs = durationMs;
    _pendingAutoPurgeMs = (autoPurgeMs > 0) ? autoPurgeMs : AUTO_PURGE_DURATION_MS;
    setFertValve(true);
    Serial.printf("[Actuators] Valve 2 (Bio-NPK) OPEN for %u mL (%u ms) + %u ms Auto-Purge\n", doseMl, durationMs, _pendingAutoPurgeMs);
}

void ActuatorManager::triggerBuffer(uint32_t doseMl) {
    closeAllValves();
    uint32_t durationMs = (uint32_t)(((float)doseMl / SEEPAGE_RATE_ML_PER_S) * 1000.0f);
    durationMs = constrain(durationMs, 1000, 30000);
    _state = ACTUATOR_BUFFERING;
    _stateStartTime = millis();
    _stateDurationMs = durationMs;
    _pendingAutoPurgeMs = 0;
    setBufferValve(true);
    Serial.printf("[Actuators] Valve 3 (pH Buffer) OPEN for %u mL (%u ms)\n", doseMl, durationMs);
}

void ActuatorManager::triggerManualPurge(uint32_t durationMs) {
    closeAllValves();
    durationMs = constrain(durationMs, 100, 2000);
    _state = ACTUATOR_MANUAL_PURGING;
    _stateStartTime = millis();
    _stateDurationMs = durationMs;
    _pendingAutoPurgeMs = 0;
    _purging = true;
    setWaterValve(true);
    Serial.printf("[Actuators] Manual Anti-Clog Hydro-Pulse active for %u ms\n", durationMs);
}

void ActuatorManager::emergencyStop() {
    closeAllValves();
    _state = ACTUATOR_EMERGENCY_STOPPED;
    _pendingAutoPurgeMs = 0;
    Serial.println("[Actuators] EMERGENCY STOP: All valves forcefully locked LOW!");
}

void ActuatorManager::update() {
    if (_state == ACTUATOR_IDLE) {
        return;
    }

    uint32_t now = millis();
    uint32_t elapsed = now - _stateStartTime;

    // Safety Watchdog: Prevent continuous running beyond MAX_VALVE_TIMEOUT_MS
    if (elapsed > MAX_VALVE_TIMEOUT_MS && _state != ACTUATOR_EMERGENCY_STOPPED) {
        emergencyStop();
        return;
    }

    if (elapsed >= _stateDurationMs) {
        if (_state == ACTUATOR_FERTILIZING && _pendingAutoPurgeMs > 0) {
            // Automatic Anti-Clog Purge Transition
            setFertValve(false);
            _purging = true;
            setWaterValve(true); // High velocity water pulse
            _state = ACTUATOR_AUTO_PURGING;
            _stateStartTime = now;
            _stateDurationMs = _pendingAutoPurgeMs;
            _pendingAutoPurgeMs = 0;
            Serial.printf("[Actuators] Executing automated %u ms clear-water pulse purge to eliminate nozzle gumming!\n", _stateDurationMs);
        } else {
            closeAllValves();
            _state = ACTUATOR_IDLE;
            Serial.println("[Actuators] Actuation cycle completed. Returning to IDLE.");
        }
    }
}

bool ActuatorManager::isWaterValveOpen() const { return _waterOpen; }
bool ActuatorManager::isFertValveOpen() const { return _fertOpen; }
bool ActuatorManager::isPhValveOpen() const { return _bufferOpen; }
bool ActuatorManager::isPurging() const { return _purging; }
ActuatorState ActuatorManager::getState() const { return _state; }
