# FloraFlow ESP32 Firmware

ESP32 firmware for the **FloraFlow** urban balcony precision irrigation & fertigation system (target board: **ESP32-WROOM-32D / NodeMCU-32S / DevKit V1**).

This directory contains **two firmware sketches**, corresponding directly to the two Android apps in this repository:

| Sketch | Directory | Hardware Status | Companion Android App |
| :--- | :--- | :--- | :--- |
| **Bench Demo Prototype** *(Primary)* | [`FloraFlow_Demo_Prototype/`](./FloraFlow_Demo_Prototype/FloraFlow_Demo_Prototype.ino) | **Final firmware tested on real hardware & used in live demo** | **[FloraFlow POC](../floraflow-poc/)** |
| **Full Concept Firmware** *(Unbuilt Hardware)* | [`FloraFlow_ESP32/`](./FloraFlow_ESP32/FloraFlow_ESP32.ino) | **Not tested on physical hardware yet** | **[FloraFlow Showcase](../floraflow-showcase/)** |

> [!IMPORTANT]
> **Looking for the working demo firmware?** Flash **[`FloraFlow_Demo_Prototype/FloraFlow_Demo_Prototype.ino`](./FloraFlow_Demo_Prototype/FloraFlow_Demo_Prototype.ino)** using `./flash_demo.sh`. It is the final firmware tested end-to-end on real ESP32 hardware during the live presentation.

---

## 1. FloraFlow Demo Prototype (Primary / Hardware-Tested)

**File:** [`FloraFlow_Demo_Prototype/FloraFlow_Demo_Prototype.ino`](./FloraFlow_Demo_Prototype/FloraFlow_Demo_Prototype.ino)

### Bench Hardware Pinout
| Pin | Type | Peripheral | Function |
| :--- | :--- | :--- | :--- |
| **GPIO 16 (D16)** | Digital Output / Hi-Z | 5V Relay Module `IN` | Controls 12V water pump (Active-LOW with Hi-Z off protection against 5V optocoupler leakage; configurable Active-HIGH) |
| **GPIO 34 (D34)** | Analog Input (`ADC1_CH6`) | Capacitive Soil Moisture Sensor v1.2 `AOUT` | 32x oversampled soil moisture reading (bench defaults: `4095` dry / `50` submerged) |
| **GPIO 2** | Digital Output | Onboard Status LED | Mirrors pump actuation state |

### Key Features
- **Closed-Loop Autonomous Irrigation:** Triggers watering below `autoDryTrigger` (default `38%`) until `autoSatisfied` (`58%`), dynamically updated via crop presets from the Android app, with configurable cycle cooldown (default `0s`) and a `60s` continuous-run safety cutoff.
- **Wi-Fi SoftAP & WebSockets:** Broadcasts SSID **`FloraFlow-Setup`** (password: `floraflow123`) at `192.168.4.1`, serving live telemetry and accepting commands on `ws://192.168.4.1/ws` (port `80`).
- **Live Calibration & Telemetry:** Streams moisture %, raw ADC, live ESP32 internal board temperature, relay/auto state, and accepts live dry/wet/manual calibration commands plus relay polarity toggling.
- **Interactive Serial Monitor (`115200` baud):** Use `./monitor.sh` for live logs and serial diagnostics.

---

## 2. FloraFlow Full Concept Firmware (Unbuilt Hardware)

**Directory:** [`FloraFlow_ESP32/`](./FloraFlow_ESP32/)

> [!NOTE]
> Designed for the envisioned full-product 3-valve multi-sensor hardware (Moisture on GPIO 34, BNC pH on GPIO 35, Graphite EC on GPIO 32, Battery ADC on GPIO 33, 3 MOSFET solenoid valves on GPIOs 26/27/25 with 200ms anti-clog pulse purge, YF-S401 flow meter on GPIO 16, and 3 tank float switches on GPIOs 18/19/23). Compiles cleanly, but has **not** been tested on physical hardware yet.

---

## Project Structure

```text
esp32/
├── FloraFlow_Demo_Prototype/
│   └── FloraFlow_Demo_Prototype.ino   # Final hardware-tested demo firmware (PRIMARY)
├── FloraFlow_ESP32/
│   ├── FloraFlow_ESP32.ino            # Full-product dual-core FreeRTOS concept firmware
│   ├── Config.h                       # Pinouts, calibration constants, network settings
│   ├── Sensors.h / .cpp               # 32x median ADC sampling, calibration curves, flow ISR
│   ├── Actuators.h / .cpp             # 3-valve MOSFET state machine, 200ms auto-purge, WDT
│   └── FloraNetwork.h / .cpp          # SoftAP, WebSockets, JSON serialization, NVS storage
├── flash_demo.sh                      # Compile & flash FloraFlow_Demo_Prototype via USB
├── flash_esp32.sh                     # Compile & flash FloraFlow_ESP32 via USB
├── monitor.sh                         # 115200-baud serial monitor helper
└── .gitignore                         # Excludes build/ outputs and temporary artifacts
```

---

## Compilation & Flashing

### Prerequisites
- **`arduino-cli`** (or Arduino IDE 2)
- **ESP32 Arduino Core:** `esp32:esp32` (tested on `3.3.10` and `4.0.0`, FQBN `esp32:esp32:esp32`)
- **Arduino Libraries:**
  - `ArduinoJson` (`>= 7.0.0`)
  - `WebSockets` by Markus Sattler (`>= 2.4.0`)

```bash
arduino-cli core install esp32:esp32
arduino-cli lib install "ArduinoJson" "WebSockets"
```

### Flash the Hardware-Tested Demo Firmware (Recommended)
```bash
./flash_demo.sh                # Auto-detects /dev/ttyUSB* or /dev/ttyACM*
./monitor.sh                   # Open 115200-baud serial monitor
```

### Manual Compile (without flashing)
```bash
arduino-cli compile --fqbn esp32:esp32:esp32 ./FloraFlow_Demo_Prototype
arduino-cli compile --fqbn esp32:esp32:esp32 ./FloraFlow_ESP32
```

Pre-compiled firmware binaries (`.merged.bin` & `.bin`) are also attached to **[GitHub Releases](https://github.com/Shadow7Walker/FloraFlow_App/releases)**.
