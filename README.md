# FloraFlow — Android Apps & ESP32 Firmware

Unified repository for the **FloraFlow** urban balcony precision irrigation & fertigation project, containing both the **Android companion apps** (Kotlin + Jetpack Compose Material 3) and the **ESP32 firmware** (Arduino / C++).

## Repository Components

| Component | Directory | Status | Description |
| :--- | :--- | :--- | :--- |
| **FloraFlow POC App** *(Primary)* | [`floraflow-poc/`](./floraflow-poc/) | **Hardware-tested & demoed live** | Companion Android app (`com.floraflow.lite`) validated end-to-end with physical ESP32 bench hardware during the live demo presentation. |
| **ESP32 Demo Prototype Firmware** *(Primary)* | [`esp32/FloraFlow_Demo_Prototype/`](./esp32/FloraFlow_Demo_Prototype/FloraFlow_Demo_Prototype.ino) | **Final firmware used in live demo** | Closed-loop ESP32 firmware for the capacitive soil moisture sensor (GPIO 34) + 12V water pump relay (GPIO 16) + SoftAP WebSocket server. |
| **FloraFlow Showcase App** *(Concept)* | [`floraflow-showcase/`](./floraflow-showcase/) | **Not hardware-tested yet** | Full-product presentation showcase & interactive Digital Twin (`com.floraflow.app`) illustrating the envisioned 3-valve, multi-sensor (Moisture + pH + EC) system. |
| **ESP32 Full Concept Firmware** *(Concept)* | [`esp32/FloraFlow_ESP32/`](./esp32/FloraFlow_ESP32/FloraFlow_ESP32.ino) | **Not hardware-tested yet** | Dual-core FreeRTOS firmware designed for the envisioned 3-valve / pH / EC hardware (paired with `floraflow-showcase/`). |

> [!IMPORTANT]
> **Looking for the working hardware-tested demo?** Use **[`floraflow-poc/`](./floraflow-poc/)** paired with **[`esp32/FloraFlow_Demo_Prototype/FloraFlow_Demo_Prototype.ino`](./esp32/FloraFlow_Demo_Prototype/FloraFlow_Demo_Prototype.ino)**. Those two components are the primary focus of this repository and were tested together on real hardware during the live demo.

---

## Pre-built Release Binaries

Download ready-to-install APKs and flashable ESP32 binaries from **[GitHub Releases](https://github.com/Shadow7Walker/FloraFlow_App/releases)**:

- **Hardware-Tested Demo (Primary):**
  - `FloraFlow-POC-v1.0.0.apk` (`com.floraflow.lite`)
  - `FloraFlow-Demo-Prototype-v1.0.0.merged.bin` (4 MB merged ESP32 image, flash at `0x0`)
  - `FloraFlow-Demo-Prototype-v1.0.0.bin` (app partition only)
- **Full-Product Concept Showcase (Untested Hardware):**
  - `FloraFlow-Showcase-v1.0.0.apk` (`com.floraflow.app`)
  - `FloraFlow-ESP32-Concept-v1.0.0.merged.bin` (4 MB merged ESP32 image, flash at `0x0`)
  - `FloraFlow-ESP32-Concept-v1.0.0.bin` (app partition only)

*(Both Android apps use distinct package IDs and can be installed side-by-side on the same device.)*

---

## Quick Start (Build from Source)

### 1. Android Apps (`floraflow-poc/` & `floraflow-showcase/`)
**Prerequisites:** JDK 17+, Android SDK with Platform **API 37.2** & Build-Tools **37.0.0** (`ANDROID_HOME` or `local.properties`).
```bash
# Primary hardware-tested POC app
cd floraflow-poc
./gradlew assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Full-product concept showcase app
cd ../floraflow-showcase
./gradlew assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 2. ESP32 Firmware (`esp32/`)
**Prerequisites:** `arduino-cli`, core `esp32:esp32`, libraries `ArduinoJson` (`>= 7.0.0`) and `WebSockets` (`>= 2.4.0`).
```bash
cd esp32
./flash_demo.sh       # Compile & flash the final hardware-tested demo firmware
./monitor.sh          # 115200-baud serial monitor
```

---

## Component Documentation
- **[FloraFlow POC App README](./floraflow-poc/README.md)**
- **[ESP32 Firmware README](./esp32/README.md)**
- **[FloraFlow Showcase App README](./floraflow-showcase/README.md)**
