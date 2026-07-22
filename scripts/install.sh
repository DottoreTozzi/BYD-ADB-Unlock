#!/usr/bin/env bash
set -euo pipefail

APK=${1:?Usage: scripts/install.sh path/to/app.apk [package.name]}
PACKAGE=${2:-de.tozzi.bydadbkeeperdiag}
PERMISSION=android.permission.WRITE_SECURE_SETTINGS

adb install -r --no-streaming "$APK"
CURRENT_USER=$(adb shell am get-current-user | tr -d '\r')

for USER_ID in 0 "$CURRENT_USER"; do
  echo "Granting $PERMISSION to user $USER_ID"
  adb shell pm grant --user "$USER_ID" "$PACKAGE" "$PERMISSION" || true
done

adb shell am start --user "$CURRENT_USER" -W -n "$PACKAGE/.MainActivity"
