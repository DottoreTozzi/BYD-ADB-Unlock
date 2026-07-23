# Changelog

## 1.3.0 — 2026-07-19

- field-tested automatic ADB recovery after a BYD100F infotainment reboot
- immediate boot/user-unlock/package-replaced activation attempt
- retry alarms after 10, 30, 60, 120, and 300 seconds
- manual one-time activation
- three-minute rescue loop with visible countdown
- externally readable diagnostic keys
- clearly separated normal and rescue controls
- conventional Android Studio/Gradle source project
- modern targetSdk 34 and Android 10 targetSdk 29 build variants

## 1.3.1 — 2026-07-21

- added launcher icon
- refactored code
- published source on GitHub

## 1.4.0 — 2026-07-23

- reduced the main screen to one button for manually enabling both ADB modes
- enlarged the scrollable status field to use the freed screen space
- moved status refresh and the three-minute rescue controls into a three-dot popup menu
- retained the existing boot receiver and retry schedule, now checking both ADB modes
- added best-effort handling of BYD Wireless ADB exactly as found in the official BYD Development Tools APK:
  - `persist.sys.adb.wiress.enable=true`
  - `sys.connect.adb.wiress=1`
- deliberately did not write `persist.sys.adb.debug.wiress.enable`; that text is only a misleading log message in the official APK
- added before/after reporting for both BYD system properties
- added German, English, Italian, Spanish and French user-interface resources
- corrected the English README so APK installation precedes the permission grants
- disabled automatic GitHub Actions builds; the workflow is manual-only
