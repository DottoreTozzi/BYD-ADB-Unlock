#!/usr/bin/env bash
set -euo pipefail

for i in {1..12}; do
  echo "===== $(date +%H:%M:%S) ====="
  printf "Tick:       "
  adb shell settings get global de_tozzi_bydadbkeeperdiag_tick
  printf "Remaining:  "
  adb shell settings get global de_tozzi_bydadbkeeperdiag_remaining
  printf "Result:     "
  adb shell settings get global de_tozzi_bydadbkeeperdiag_last_result
  sleep 1
done
