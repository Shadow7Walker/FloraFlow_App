#!/usr/bin/env bash
set -e

PORT="${1:-}"

if [ -z "$PORT" ]; then
    PORT=$(ls /dev/ttyUSB* /dev/ttyACM* 2>/dev/null | head -n 1 || true)
fi

if [ -z "$PORT" ]; then
    echo "❌ No ESP32 serial port detected! Please connect your ESP32 via USB."
    echo "Usage: ./flash_demo.sh /dev/ttyUSB0"
    exit 1
fi

echo "================================================================="
echo "  FLORAFLOW: Flashing Bench Demo Prototype Firmware"
echo "  Target Port: $PORT"
echo "================================================================="

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SKETCH_DIR="$SCRIPT_DIR/FloraFlow_Demo_Prototype"

echo "Compiling and Uploading via Arduino CLI..."
if command -v arduino-cli >/dev/null 2>&1; then
    arduino-cli compile --upload -p "$PORT" --fqbn esp32:esp32:esp32 "$SKETCH_DIR"
else
    flatpak run --command=/app/arduino-ide/resources/app/lib/backend/resources/arduino-cli cc.arduino.IDE2 \
        compile --upload -p "$PORT" --fqbn esp32:esp32:esp32 "$SKETCH_DIR"
fi

echo "================================================================="
echo "✅ FLORAFLOW DEMO PROTOTYPE FIRMWARE FLASHED SUCCESSFULLY!"
echo "  - Pin D16 : 12V Water Pump Relay"
echo "  - Pin D34 : Capacitive Moisture Sensor"
echo "  - SoftAP  : 'FloraFlow-Setup' (Password: floraflow123)"
echo "  - Serial  : 115200 baud (Interactive commands available)"
echo "================================================================="
