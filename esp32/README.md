# FloraFlow ESP32 Firmware

Hardware-tested ESP32 firmware for the **FloraFlow** bench prototype (target board: **ESP32-WROOM-32D / NodeMCU-32S / DevKit V1**), paired with **[FloraFlow POC](../floraflow-poc/)**.

**Sketch:** [`FloraFlow_Demo_Prototype/FloraFlow_Demo_Prototype.ino`](./FloraFlow_Demo_Prototype/FloraFlow_Demo_Prototype.ino)

---

## Hardware Pinout

| Pin | Type | Peripheral | Function |
| :--- | :--- | :--- | :--- |
| **GPIO 16 (D16)** | Digital Output / Hi-Z | 5V Relay Module `IN` | Controls 12V water pump (Active-LOW with Hi-Z off protection against 5V optocoupler leakage; configurable Active-HIGH) |
| **GPIO 34 (D34)** | Analog Input (`ADC1_CH6`) | Capacitive Soil Moisture Sensor v1.2 `AOUT` | 32x oversampled soil moisture reading (bench defaults: `4095` dry / `50` submerged) |
| **GPIO 2** | Digital Output | Onboard Status LED | Mirrors pump actuation state |

---

## Key Features

- **Closed-Loop Autonomous Irrigation:** Triggers watering below `autoDryTrigger` (default `38%`) until `autoSatisfied` (`58%`), dynamically updated via crop presets from the Android app, with configurable cycle cooldown (default `0s`) and a `60s` continuous-run safety cutoff.
- **Wi-Fi SoftAP & WebSockets:** Broadcasts SSID **`FloraFlow-Setup`** (password: `floraflow123`) at `192.168.4.1`, serving live telemetry and accepting commands on `ws://192.168.4.1/ws` (port `80`).
- **Live Calibration & Telemetry:** Streams moisture %, raw ADC, live ESP32 internal board temperature, relay/auto state, and accepts live dry/wet/manual calibration commands plus relay polarity toggling.
- **Interactive Serial Monitor (`115200` baud):** Use `./monitor.sh` for live logs and serial diagnostics.

---

## Structure

```text
esp32/
├── FloraFlow_Demo_Prototype/
│   └── FloraFlow_Demo_Prototype.ino   # Final hardware-tested demo firmware
├── flash_demo.sh                      # Compile & flash via USB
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

### Flash via USB
```bash
./flash_demo.sh                # Auto-detects /dev/ttyUSB* or /dev/ttyACM*
./monitor.sh                   # Open 115200-baud serial monitor
```

### Compile Only
```bash
arduino-cli compile --fqbn esp32:esp32:esp32 ./FloraFlow_Demo_Prototype
```
