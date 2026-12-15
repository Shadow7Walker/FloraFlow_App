# FloraFlow Showcase (Full-Product Concept App)

> [!NOTE]
> **Presentation Showcase — Not Hardware-Tested Yet**  
> The full 3-valve, multi-sensor (Moisture + BNC pH + Graphite EC) hardware envisioned for the final product has **not been built yet**. As of `v1.0.0`, this app serves as a presentation showcase and interactive **Digital Twin** demonstrating the target product experience.  
> For the working, hardware-tested POC app used in the live demo, see **[`floraflow-poc/`](../floraflow-poc/)**.

> **Native Android concept application for precision balcony farming, closed-loop soil telemetry, and automated organic fertigation.**  
> Built with **Kotlin, Jetpack Compose Material 3, and Coroutines/Flow**.

---

## 📱 Application Overview

The Flora-Flow Android app connects to the ESP32 edge controller via local Wi-Fi, streaming real-time soil telemetry (capacitive moisture %, glass BNC pH, and graphite EC salinity), monitoring fluid reservoir levels, and orchestrating micro-solenoid fertigation with automated anti-clog purges.

```
+-------------------------------------------------------------------------+
|                      FLORA-FLOW MOBILE DASHBOARD                        |
|                                                                         |
|  [Header]     Flora-Flow • Balcony Precision Fertigation  [Battery --%] |
|  [Preset]     Active Crop: Cherry Tomato (15-15-30 Liquid Seaweed)       |
|  [Alert]      Agronomic Diagnostics (pH Lockout / Hypoxia / Salinity)   |
|                                                                         |
|  [Telemetry]  +-------------+    +-------------+    +-------------+     |
|               |  MOISTURE   |    |   SOIL PH   |    | EC SALINITY |     |
|               |    -- %     |    |   --. - pH  |    |  -.-- mS/cm |     |
|               | 45% - 65%   |    |  6.0 - 6.8  |    |  1.8 - 2.5  |     |
|               +-------------+    +-------------+    +-------------+     |
|                                                                         |
|  [Actuators]  [ V1: Water ]     [ V2: Bio-NPK ]     [ V3: Buffer ]      |
|               Status: OFF       Status: OFF         Status: OFF         |
|               Purge: 200ms Pulse Purge IDLE (Clean)                     |
+-------------------------------------------------------------------------+
|  [Tabs]    Dashboard   |   Crops   |   Controls   |  Analytics  | Config|
+-------------------------------------------------------------------------+
```

---

## 🎨 Botanical Dark Theme System

Designed with a high-contrast, energy-efficient botanical dark palette:
- **Background Dark**: `#0A0F0D` (Deep forest midnight)
- **Surface Dark / Cards**: `#111A15` / `#16241D`
- **Emerald Primary**: `#00E599` (Optimal status & brand accent)
- **Water Blue**: `#38BDF8` (Clear water irrigation)
- **Bio-NPK Purple**: `#A855F7` (Liquid organic nutrient dosing)
- **pH Buffer Orange**: `#FB923C` (pH base buffer dosing)
- **Amber Warning**: `#F59E0B` (Sub-optimal threshold alerts)
- **Coral Alert**: `#EF4444` (Critical hypoxia or severe acidity lockout)

---

## 🌿 Complete 5-Screen Feature Suite

### 1. Dashboard (`DashboardScreen.kt`)
- **Real-Time Soil Dials**: Capacitive Moisture %, Potentiometric pH, and EC Salinity with status chips (`OPTIMAL`, `DRY`, `ACIDIC`, `SALINE`, or `OFFLINE`).
- **Disconnected State Handling**: Renders clean `--` values with disabled tracks when offline, eliminating phantom progress bars or fake readings.
- **Reservoir Tank Monitor**: Live float switch statuses for Water, Bio-NPK, and Buffer tanks.
- **Actuation & Anti-Clog Delivery Grid**: Real-time status chips for Valve 1, Valve 2, Valve 3, and the active 200ms pulse purge indicator.
- **Quick Action Bar**: Instant trigger buttons for water, fertilizer, and manual pulse flush.

### 2. Crop Presets & Digital Twin Bench (`CropProfilesScreen.kt`)
- **5 Balcony Container Profiles**:
  - **Cherry Tomato**: 45–65% moisture, 6.0–6.8 pH, 1.8–2.5 mS/cm (*Formula: 15-15-30 Liquid Seaweed*)
  - **Culinary Basil**: 50–70% moisture, 6.0–6.5 pH, 1.0–1.6 mS/cm (*Formula: 10-10-10 Fish Hydrolysate*)
  - **Organic Spinach**: 60–80% moisture, 6.5–7.0 pH, 1.4–2.0 mS/cm (*Formula: 8-15-36 Humic Extract*)
  - **Microgreens & Mint**: 70–85% moisture, 5.5–6.5 pH, 0.8–1.4 mS/cm (*Formula: Dilute Kelp Seep*)
  - **Balcony Chilies**: 40–60% moisture, 5.8–6.5 pH, 2.0–2.8 mS/cm (*Formula: 12-10-25 High-Potash Seep*)
- **Clear Target Recipe Labeling**: Thresholds explicitly labeled as `TARGET MOIST`, `TARGET PH`, and `TARGET EC`.
- **Interactive Twin Sliders**: Allows bench testing agronomic alert algorithms under simulated drought, hypoxia, or salt-burn conditions.

### 3. Manual Actuation Console (`ManualControlsScreen.kt`)
- Direct micro-solenoid duration and dose sliders:
  - **Valve 1**: Water duration (1s – 30s)
  - **Valve 2**: Bio-NPK dose (2 mL – 25 mL) + Automated 200ms purge
  - **Valve 3**: pH Base Buffer dose (2 mL – 20 mL)
- **200ms Anti-Clog Hydro-Pulse**: Manual trigger for immediate manifold flushing.
- **Emergency Stop**: High-priority kill-switch closing all valves simultaneously.

### 4. Agronomic Analytics & ROI Log (`AnalyticsScreen.kt`)
- **7-Day Hydration & EC Waveforms**: Custom Canvas chart with optimal target bands.
- **Water Conservation Counter**: Tracks cumulative liters saved vs. conventional sprinkler evaporation loss (65% reduction).
- **Chronological Dosing Event Log**: Details timestamped fertigation events with "200ms Purged" verification badges.

### 5. Settings & Wi-Fi Provisioning (`SettingsScreen.kt`)
- **Hardware Mode / Demo Twin Toggle**: Switch seamlessly between live ESP32 Wi-Fi hardware and built-in simulation.
- **SoftAP IP Configuration**: Configurable target IP (defaults to `192.168.4.1`).
- **ESP32 Pinout Cheat-Sheet**: Integrated reference table showing GPIO mappings and FreeRTOS safety interlocks.

---

## ⚡ Performance & Battery Optimizations

1. **Idle Animation CPU Protection**: `rememberInfiniteTransition` is conditionally scoped to only run when valves or purges are active (`if (isOpen)`), eliminating 60/120 Hz render ticks when stationary.
2. **Null-Safe Telemetry**: Replaced forced unwraps with null-safe branch checks (`!isOnline || moisture == null -> "OFFLINE"`).
3. **Canvas Path Hoisting**: Curve coordinate lists and date formatters are memoized via `remember {}` to eliminate per-frame allocations.
4. **Auto-Reconnect Loop**: Built-in 5-second exponential backoff auto-reconnects when the ESP32 comes within Wi-Fi range.
5. **Stale Telemetry Eviction**: Immediately clears numbers to `--` upon disconnect.

---

## 🛠️ Tech Stack & Toolchain

- **Language**: Kotlin 2.3.20 (JVM 17)
- **UI Toolkit**: Jetpack Compose Material 3 (BOM `2026.03.01`) + Navigation 3
- **Networking**: OkHttp 4.12.0 WebSockets
- **Serialization**: Kotlinx Serialization JSON (`1.7.3`)
- **Build System**: Gradle 9.1.0, AGP 9.0.1
- **SDK**: `minSdk = 24`, `compileSdk = 37.2`, `targetSdk = 37`

---

## 🚀 Building & Installing

### Compile Debug APK & Run Unit Tests
```bash
./gradlew assembleDebug testDebugUnitTest
```

### Install onto Device via ADB
```bash
adb install -r ./app/build/outputs/apk/debug/app-debug.apk
```
