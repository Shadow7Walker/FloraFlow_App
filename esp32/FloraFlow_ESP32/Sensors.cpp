#include "Sensors.h"
#include <algorithm>

volatile uint32_t SensorManager::flowPulseCount = 0;
portMUX_TYPE SensorManager::flowMux = portMUX_INITIALIZER_UNLOCKED;
SensorManager sensors;

void IRAM_ATTR SensorManager::onFlowPulse() {
    portENTER_CRITICAL_ISR(&flowMux);
    flowPulseCount++;
    portEXIT_CRITICAL_ISR(&flowMux);
}

SensorManager::SensorManager()
    : _filteredMoisture(50.0f),
      _filteredPh(6.5f),
      _filteredEc(1.8f),
      _filteredBattery(3.8f) {}

void SensorManager::begin() {
    // Configure Analog Input Pins
    pinMode(PIN_SOIL_MOISTURE, INPUT);
    pinMode(PIN_SOIL_PH, INPUT);
    pinMode(PIN_SOIL_EC, INPUT);
    pinMode(PIN_BATTERY_SENSE, INPUT);

    // Set 11dB attenuation (up to ~3.3V input range) on ADC1 channels
    analogSetPinAttenuation(PIN_SOIL_MOISTURE, ADC_11db);
    analogSetPinAttenuation(PIN_SOIL_PH, ADC_11db);
    analogSetPinAttenuation(PIN_SOIL_EC, ADC_11db);
    analogSetPinAttenuation(PIN_BATTERY_SENSE, ADC_11db);

    // Digital Inputs with Internal Pull-Ups
    pinMode(PIN_LEVEL_WATER, INPUT_PULLUP);
    pinMode(PIN_LEVEL_FERT, INPUT_PULLUP);
    pinMode(PIN_LEVEL_BUFFER, INPUT_PULLUP);

    // Flow Meter Interrupt
    pinMode(PIN_FLOW_METER, INPUT_PULLUP);
    attachInterrupt(digitalPinToInterrupt(PIN_FLOW_METER), SensorManager::onFlowPulse, RISING);

    // Seed initial filters
    update();
}

uint16_t SensorManager::readOversampledADC(uint8_t pin, uint8_t samples) {
    if (samples == 0) samples = 1;
    if (samples > 32) samples = 32;

    uint16_t raw[32];
    for (uint8_t i = 0; i < samples; i++) {
        raw[i] = analogRead(pin);
        delayMicroseconds(100);
    }

    // Sort to extract median and reject transient spikes
    std::sort(raw, raw + samples);
    uint32_t sum = 0;
    uint8_t trim = samples / 4; // Trim top & bottom 25%
    for (uint8_t i = trim; i < samples - trim; i++) {
        sum += raw[i];
    }
    return (uint16_t)(sum / (samples - (2 * trim)));
}

void SensorManager::update() {
    // 1. Soil Moisture
    uint16_t rawMoist = readOversampledADC(PIN_SOIL_MOISTURE, 32);
    float moist = (float)(MOISTURE_AIR_ADC - rawMoist) * 100.0f / (float)(MOISTURE_AIR_ADC - MOISTURE_WATER_ADC);
    moist = constrain(moist, 0.0f, 100.0f);
    _filteredMoisture = (_filteredMoisture * 0.7f) + (moist * 0.3f);

    // 2. Soil pH
    uint16_t rawPh = readOversampledADC(PIN_SOIL_PH, 32);
    float voltageMv = ((float)rawPh / 4095.0f) * 3300.0f;
    // LM358 pH probe formula (offset calibrated around neutral 2.5V or divider equivalent)
    float calculatedPh = 7.0f + ((1650.0f - voltageMv) / (PH_SLOPE_MV_PER_PH * 3.0f));
    calculatedPh = constrain(calculatedPh, 3.5f, 9.5f);
    _filteredPh = (_filteredPh * 0.8f) + (calculatedPh * 0.2f);

    // 3. Soil EC Salinity
    uint16_t rawEc = readOversampledADC(PIN_SOIL_EC, 32);
    float ecVal = 0.2f + (((float)(rawEc - EC_ADC_MIN) / (float)(EC_ADC_MAX - EC_ADC_MIN)) * 3.8f);
    ecVal = constrain(ecVal, 0.1f, 5.0f);
    _filteredEc = (_filteredEc * 0.7f) + (ecVal * 0.3f);

    // 4. Battery Voltage
    uint16_t rawBatt = readOversampledADC(PIN_BATTERY_SENSE, 16);
    float battVolts = ((float)rawBatt / 4095.0f) * 3.3f * BATT_DIVIDER_RATIO;
    _filteredBattery = (_filteredBattery * 0.9f) + (battVolts * 0.1f);
}

float SensorManager::readMoisture() {
    return _filteredMoisture;
}

float SensorManager::readPh() {
    return _filteredPh;
}

float SensorManager::readEc() {
    return _filteredEc;
}

float SensorManager::readBatteryVoltage() {
    return _filteredBattery;
}

int SensorManager::calculateBatteryPercent(float voltage) {
    if (voltage >= BATT_FULL_VOLTS) return 100;
    if (voltage <= BATT_EMPTY_VOLTS) return 0;
    return (int)(((voltage - BATT_EMPTY_VOLTS) / (BATT_FULL_VOLTS - BATT_EMPTY_VOLTS)) * 100.0f);
}

bool SensorManager::isWaterLevelOk() {
    // Float switch: Active LOW (pulled to GND when submerged/floating)
    return digitalRead(PIN_LEVEL_WATER) == LOW;
}

bool SensorManager::isNpkLevelOk() {
    return digitalRead(PIN_LEVEL_FERT) == LOW;
}

bool SensorManager::isPhBufferLevelOk() {
    return digitalRead(PIN_LEVEL_BUFFER) == LOW;
}

float SensorManager::getAccumulatedFlowLiters() {
    uint32_t pulses;
    portENTER_CRITICAL(&flowMux);
    pulses = flowPulseCount;
    portEXIT_CRITICAL(&flowMux);
    return (float)pulses / FLOW_PULSES_PER_LITER;
}

void SensorManager::resetFlowAccumulator() {
    portENTER_CRITICAL(&flowMux);
    flowPulseCount = 0;
    portEXIT_CRITICAL(&flowMux);
}
