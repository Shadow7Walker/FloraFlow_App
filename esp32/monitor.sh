#!/usr/bin/env bash
set -e

PORT="${1:-}"

if [ -z "$PORT" ]; then
    PORT=$(ls /dev/ttyUSB* /dev/ttyACM* 2>/dev/null | head -n 1 || true)
fi

if [ -z "$PORT" ]; then
    echo "❌ No ESP32 serial port detected! Please connect your ESP32 via USB."
    echo "Usage: ./esp32/monitor.sh [/dev/ttyUSB0]"
    exit 1
fi

echo "================================================================="
echo "  FLORAFLOW: Live Serial Monitor (115200 baud)"
echo "  Port: $PORT"
echo "  Press Ctrl+C to exit."
echo "================================================================="

# Set baud rate and terminal attributes
stty -F "$PORT" 115200 raw -echo -hupcl 2>/dev/null || stty -F "$PORT" 115200 raw -echo

# Stream incoming data directly to stdout
cat "$PORT"
