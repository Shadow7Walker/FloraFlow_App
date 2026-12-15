#ifndef CONFIG_H
#define CONFIG_H

#include <Arduino.h>

// =============================================================================
// FLORA-FLOW HARDWARE PINOUT ASSIGNMENTS (ESP32-WROOM-32D / NodeMCU-32S)
// =============================================================================

// --- 1. Analog Soil Probe Suite (ADC1 ONLY - Safe with Wi-Fi) ---
#define PIN_SOIL_MOISTURE   34   // ADC1_CH6: Capacitive Moisture Probe v1.2
#define PIN_SOIL_PH         35   // ADC1_CH7: Glass BNC pH Sensor Board (via LM358)
#define PIN_SOIL_EC         32   // ADC1_CH4: Graphite EC Salinity Probe
#define PIN_BATTERY_SENSE   33   // ADC1_CH5: 1S LiFePO4 / Li-Ion Battery Voltage Divider

// --- 2. Digital Actuator Outputs (MOSFET Gates) ---
#define PIN_VALVE_WATER     26   // Valve 1: Clear Water Irrigation Line (MOSFET Ch 1)
#define PIN_VALVE_FERT      27   // Valve 2: Liquid Bio-NPK Nutrient Line (MOSFET Ch 2)
#define PIN_VALVE_BUFFER    25   // Valve 3: pH Base Buffer Line (MOSFET Ch 3)

// --- 3. Digital Inputs & Interlocks ---
#define PIN_FLOW_METER      16   // YF-S401 Subsurface Flow Meter (Hardware Interrupt)
#define PIN_LEVEL_WATER     18   // Main Water Tank Float Switch (Active LOW, Internal Pullup)
#define PIN_LEVEL_FERT      19   // Bio-NPK Nutrient Tank Float Switch (Active LOW, Internal Pullup)
#define PIN_LEVEL_BUFFER    23   // pH Buffer Tank Float Switch (Active LOW, Internal Pullup)

// =============================================================================
// SENSOR CALIBRATION PARAMETERS
// =============================================================================

// Capacitive Moisture Sensor v1.2 (12-bit ADC: 0 - 4095)
// Air ~ 3100 (0%), Submerged Water ~ 1250 (100%)
#define MOISTURE_AIR_ADC       3100
#define MOISTURE_WATER_ADC     1250

// pH Probe Calibration (LM358 output: ~2.5V at pH 7.0, -0.18V / pH unit)
#define PH_ADC_NEUTRAL_VAL     2048   // ~1.65V to 2.5V depending on divider / trim
#define PH_SLOPE_MV_PER_PH     59.16f // Nernstian slope constant at 25C

// EC Salinity Probe Calibration (0.2 mS/cm to 4.0 mS/cm)
#define EC_ADC_MIN             250
#define EC_ADC_MAX             3600

// Flow Meter Calibration (YF-S401)
#define FLOW_PULSES_PER_LITER  5850.0f

// Battery Voltage Divider (e.g. 100k / 100k divider on 3.7V - 4.2V battery)
#define BATT_DIVIDER_RATIO     2.0f
#define BATT_FULL_VOLTS        4.20f
#define BATT_EMPTY_VOLTS       3.20f

// =============================================================================
// FLUIDIC ACTUATION TIMINGS & SAFETY INTERLOCKS
// =============================================================================

#define AUTO_PURGE_DURATION_MS 200    // Signature 200ms clear-water pulse purge
#define MAX_VALVE_TIMEOUT_MS   60000  // Safety watchdog cutoff (60 seconds max)
#define SEEPAGE_RATE_ML_PER_S  2.0f   // Estimated gravity seep rate (~120 mL/min)

// =============================================================================
// NETWORK & WEBSOCKET CONFIGURATION
// =============================================================================

#define WIFI_AP_SSID           "FloraFlow-Setup"
#define WIFI_AP_PASSWORD       "floraflow123"
#define WIFI_AP_IP             IPAddress(192, 168, 4, 1)
#define WIFI_AP_GATEWAY        IPAddress(192, 168, 4, 1)
#define WIFI_AP_SUBNET         IPAddress(255, 255, 255, 0)
#define WEBSOCKET_PORT         80
#define TELEMETRY_INTERVAL_MS  1000   // 1 Hz JSON telemetry stream

#endif // CONFIG_H
