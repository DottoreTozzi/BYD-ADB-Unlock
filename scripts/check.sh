#!/usr/bin/env bash
set -euo pipefail

PACKAGE=de.tozzi.bydadbkeeperdiag

echo "Device:"
adb devices -l

echo
echo "Current user:"
adb shell am get-current-user

echo
echo "ADB state:"
adb shell settings get global adb_enabled
printf "BYD Wireless enabled: "
adb shell getprop persist.sys.adb.wiress.enable
printf "BYD Wireless connection: "
adb shell getprop sys.connect.adb.wiress
adb shell getprop init.svc.adbd
adb shell getprop service.adb.tcp.port

echo
echo "Package permission:"
adb shell dumpsys package "$PACKAGE" | grep -A4 WRITE_SECURE_SETTINGS || true

echo
echo "Scheduled retries:"
adb shell dumpsys alarm | grep -A8 -B3 "$PACKAGE" || true
