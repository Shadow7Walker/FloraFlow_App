# FloraFlow POC (Hardware-Tested Companion App)

> **Primary, hardware-validated Android app for the FloraFlow ESP32 bench prototype.**  
> Tested live with physical ESP32 + capacitive soil moisture sensor + 12V water pump relay hardware and showcased in the live demo presentation.

*(Previously referred to as `FloraFlow Lite` / `app-lite`; package ID remains `com.floraflow.lite` for clean upgrades and side-by-side installation with [`floraflow-showcase`](../floraflow-showcase/).)*

---

## Features

- **Live ESP32 WebSocket Telemetry:** Connects directly to the ESP32 SoftAP (`ws://192.168.4.1/ws`, configurable IP) with automatic reconnect.
- **Capacitive Soil Moisture Sensing & Calibration:**
  - Displays live moisture percentage and raw 12-bit ADC readings.
  - One-tap **Dry Air (0%)** and **Submerged Water (100%)** live calibration, custom manual ADC bounds, and reset to bench-calibrated defaults (`Dry: 4095`, `Wet: 50`).
- **Autonomous Irrigation Mode:**
  - Synchronizes active crop moisture thresholds (`minMoisture` / `maxMoisture`) and auto-mode state with the ESP32.
  - Configurable **autonomous cooldown** slider (`0s`–`3600s`, default `0s`).
  - **5 Crop Presets:** `Bench Demo` (38–58%), `Cherry Tomato` (45–65%), `Culinary Basil` (50–70%), `Mint & Greens` (70–85%), and `Balcony Chilies` (40–60%).
- **Manual Pump & Timed Water Bursts:**
  - Direct ON/OFF 12V pump relay toggle (`PUMP_ON` / `PUMP_OFF`).
  - Adjustable timed water burst (`1s`–`30s`, default `3s`) with live countdown and app-level safety shutoff.
  - Configurable relay polarity (**Active-LOW** for optocoupler relays or **Active-HIGH**).
  - Dedicated **Emergency Stop** (`EMERGENCY_STOP`) to halt actuation immediately.

---

## ESP32 WebSocket Protocol (`ws://192.168.4.1/ws`)

### Incoming Telemetry (ESP32 → App)
```json
{
  "moisture": 46.2,
  "rawAdc": 2210,
  "waterValveOpen": false,
  "autoModeEnabled": true,
  "adcDryAir": 4095,
  "adcSubmerged": 50,
  "temperature": 31.4,
  "batteryVoltage": 12.0,
  "cooldownSeconds": 0,
  "activeProfileId": "demo"
}
```

### Outgoing Commands (App → ESP32)
- **Manual Pump:** `{"cmd": "PUMP_ON"}` / `{"cmd": "PUMP_OFF"}`
- **Timed Water Pulse:** `{"cmd": "TRIGGER_WATER", "durationMs": 3000}`
- **Emergency Stop:** `{"cmd": "EMERGENCY_STOP"}`
- **Autonomous Mode:** `{"cmd": "SET_AUTO_MODE", "enabled": true}`
- **Crop Profile:** `{"cmd": "SET_CROP_PROFILE", "profileId": "demo", "minMoisture": 38.0, "maxMoisture": 58.0}`
- **Cooldown:** `{"cmd": "SET_COOLDOWN", "cooldownSeconds": 0}`
- **Relay Polarity:** `{"cmd": "SET_RELAY_POLARITY", "activeLow": true}`
- **Calibration:** `{"cmd": "CALIBRATE_SENSOR", "mode": "manual", "dry": 4095, "wet": 50, "value": 4095}`

---

## Tech Stack & Build

- **Language & UI:** Kotlin 2.3.20, Jetpack Compose Material 3 (BOM `2026.03.01`), Edge-to-Edge (`SystemBarStyle.dark`)
- **Networking & JSON:** OkHttp `4.12.0` WebSockets, `kotlinx-serialization-json` `1.7.3`
- **Build System:** Gradle `9.1.0`, AGP `9.0.1`, JVM 17, `compileSdk` `37.2`, `minSdk` `24`, `targetSdk` `37`

```bash
./gradlew assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
