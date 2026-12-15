#!/usr/bin/env bash
set -e

PORT="${1:-}"

if [ -z "$PORT" ]; then
    PORT=$(ls /dev/ttyUSB* /dev/ttyACM* 2>/dev/null | head -n 1 || true)
fi

if [ -z "$PORT" ]; then
    echo "❌ No ESP32 serial port detected! Please connect your ESP32 via USB."
    echo "Usage: ./flash_esp32.sh /dev/ttyUSB0"
    exit 1
fi

echo "================================================================="
echo "  FLORA-FLOW: Flashing ESP32 FreeRTOS Firmware"
echo "  Target Port: $PORT"
echo "================================================================="

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BIN_DIR="$SCRIPT_DIR/build"

# Check if prebuilt binaries + esptool are available; otherwise compile and upload via Arduino CLI
if [ -f "$BIN_DIR/FloraFlow_ESP32.ino.bin" ] && command -v esptool.py >/dev/null 2>&1; then
    ESPTOOL="esptool.py"
elif [ -f "$BIN_DIR/FloraFlow_ESP32.ino.bin" ] && python3 -m esptool version >/dev/null 2>&1; then
    ESPTOOL="python3 -m esptool"
else
    echo "Compiling and uploading via Arduino CLI..."
    if command -v arduino-cli >/dev/null 2>&1; then
        arduino-cli compile --upload -p "$PORT" --fqbn esp32:esp32:esp32 "$SCRIPT_DIR/FloraFlow_ESP32"
    else
        flatpak run --command=/app/arduino-ide/resources/app/lib/backend/resources/arduino-cli cc.arduino.IDE2 \
            compile --upload -p "$PORT" --fqbn esp32:esp32:esp32 "$SCRIPT_DIR/FloraFlow_ESP32"
    fi
    echo "✅ Firmware flashed successfully via Arduino CLI!"
    exit 0
fi

echo "Flashing merged 4MB image via esptool..."
$ESPTOOL --chip esp32 --port "$PORT" --baud 921600 --before default_reset --after hard_reset write_flash -z --flash_mode dio --flash_freq 80m --flash_size 4MB \
    0x1000 "$BIN_DIR/FloraFlow_ESP32.ino.bootloader.bin" \
    0x8000 "$BIN_DIR/FloraFlow_ESP32.ino.partitions.bin" \
    0x10000 "$BIN_DIR/FloraFlow_ESP32.ino.bin"

echo "================================================================="
echo "✅ FLORA-FLOW ESP32 FIRMWARE FLASHED SUCCESSFULLY!"
echo "  1. ESP32 is now broadcasting SoftAP: 'FloraFlow-Setup' (pw: floraflow123)"
echo "  2. Connect your phone Wi-Fi to 'FloraFlow-Setup'"
echo "  3. Open Flora-Flow Android app to receive live 1 Hz soil telemetry!"
echo "================================================================="
