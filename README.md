# FloraFlow Android Apps

Companion Android applications for the **FloraFlow** urban balcony precision irrigation & fertigation project, built with **Kotlin**, **Jetpack Compose (Material 3)**, **OkHttp WebSockets**, and **Kotlinx Serialization**.

This repository contains **two Android apps** with distinct roles:

| App | Directory | Package ID | Hardware Status | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| **FloraFlow POC** *(Primary)* | [`floraflow-poc/`](./floraflow-poc/) | `com.floraflow.lite` | **Tested on real ESP32 hardware & demoed live** | Active companion app for the working ESP32 bench prototype (capacitive soil moisture sensor + 12V water pump relay). |
| **FloraFlow Showcase** *(Concept)* | [`floraflow-showcase/`](./floraflow-showcase/) | `com.floraflow.app` | **Not tested on physical hardware yet** | Full-product presentation showcase & interactive digital twin illustrating the envisioned multi-sensor (moisture + pH + EC) 3-valve fertigation system. |

> [!IMPORTANT]
> **Looking for the working hardware app?** Start with **[`floraflow-poc/`](./floraflow-poc/)** (previously named `app-lite`). It is the primary focus of this repository and was validated end-to-end with physical ESP32 hardware during the live demo presentation.

---

## Pre-built APKs

Download ready-to-install APKs from the **[GitHub Releases](https://github.com/Shadow7Walker/FloraFlow_App/releases)** page:
- **`FloraFlow-POC-v1.0.0.apk`** — Hardware-tested POC app (`com.floraflow.lite`)
- **`FloraFlow-Showcase-v1.0.0.apk`** — Full-product concept showcase app (`com.floraflow.app`)

Both apps use distinct package IDs and can be installed side-by-side on the same Android device.

---

## Building from Source

### Prerequisites
- **JDK 17+** (Gradle 9.1.0 wrapper is included; Kotlin targets JVM 17)
- **Android SDK** with Platform **API 37.2** and Build-Tools **37.0.0** (`ANDROID_HOME` set or `sdk.dir` configured in `local.properties`)

### Build & Install FloraFlow POC (Primary)
```bash
cd floraflow-poc
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Build & Install FloraFlow Showcase (Concept)
```bash
cd floraflow-showcase
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Documentation
- **[FloraFlow POC README](./floraflow-poc/README.md)** — Features, ESP32 SoftAP WebSocket protocol, calibration defaults, and bench hardware details.
- **[FloraFlow Showcase README](./floraflow-showcase/README.md)** — Concept architecture, 5-screen presentation UI, and built-in digital twin simulator.
