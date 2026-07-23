# BYD ADB Rescue

**English** | [Deutsch](README.de.md) | [Italiano](README.it.md) | [Español](README.es.md) | [Français](README.fr.md)

BYD ADB Rescue is an unofficial, open-source recovery utility for Android-based BYD infotainment systems. Version 1.4 checks and restores both ADB modes used by current BYD software:

- standard Android ADB through `Settings.Global.adb_enabled=1`
- BYD Wireless ADB through `persist.sys.adb.wiress.enable=true` and `sys.connect.adb.wiress=1`

The deliberately misspelled word `wiress` is used by BYD itself. The two properties above were derived from the official `BydDevelopmentTools` APK for the `BYD100F` head unit.

## Purpose

The app is designed for a simple user task: install it while ADB access is available, grant the required permission, open it once and press one button. After that, the boot receiver checks both ADB modes after infotainment restarts and restores missing values automatically.

The main screen contains:

- a large status and diagnostic box
- one button, **Enable both ADB modes**
- a three-dot menu for status refresh and the optional three-minute rescue loop

The interface follows the Android system language and is available in English, German, Italian, Spanish and French.

## Proven setup

The standard `adb_enabled` recovery path has been field-tested on:

- BYD ATTO 3 EVO
- head unit `BYD100F`
- Android 14 / API 34
- active Android user 10
- normal infotainment reboot

After reboot, the app restored `adb_enabled=1`; `adbd` and TCP port `5555` were reachable again.

The BYD Wireless ADB path uses the exact properties written by the official BYD app. A sideloaded APK may nevertheless be prevented from changing system properties by firmware permissions or SELinux. The app therefore reads every value back and reports the real result instead of assuming success.

## Prerequisites

- ADB must already be enabled and authorised on the vehicle for the initial installation.
- `adb` must be available on the computer used for installation.
- Choose the APK that matches the infotainment generation.
- The vehicle should be parked while installing and testing.

This utility cannot create initial ADB access. It preserves or restores access that has already been enabled.

## Builds

| APK variant | Intended system | Target SDK | Gradle task |
|---|---|---:|---|
| `modern` | current Android 14 BYD systems | 34 | `assembleModernRelease` |
| `android10` | older Android 10 BYD systems | 29 | `assembleAndroid10Release` |

Both variants require at least Android 8.0 / API 26.

## 1. Install the APK

Download the appropriate APK from the [Releases](../../releases) page:

- `BYD-ADB-Unlock-Android-14-v1.4.0.apk` — current Android 14 systems
- `BYD-ADB-Unlock-Android-10-v1.4.0.apk` — older Android 10 systems

Install it first:

```bash
adb install BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

To update an existing installation:

```bash
adb install -r BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

If streaming installation fails:

```bash
adb install --no-streaming -r BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

A successful installation prints `Success`.

## 2. Grant the permission after installation

The app cannot grant `WRITE_SECURE_SETTINGS` to itself. Determine the active Android user:

```bash
adb shell am get-current-user
```

Then grant the permission to user 0 and to the active user. Replace `10` if the vehicle reports a different user ID:

```bash
adb shell pm grant --user 0 \
  de.tozzi.bydadbkeeperdiag \
  android.permission.WRITE_SECURE_SETTINGS

adb shell pm grant --user 10 \
  de.tozzi.bydadbkeeperdiag \
  android.permission.WRITE_SECURE_SETTINGS
```

For a debug build, use the package name `de.tozzi.bydadbkeeperdiag.debug` instead.

## 3. Open the app once

Open **BYD ADB Rescue** and press **Enable both ADB modes**.

The first launch is important because Android keeps newly installed apps in a stopped state until they have been opened. Once launched, the app can receive the boot broadcasts used for automatic recovery.

The status box shows:

- trigger, user ID and app UID
- whether `WRITE_SECURE_SETTINGS` is granted
- value before the attempt
- whether a write was necessary
- whether the write call was accepted
- value read back afterwards

This diagnostic output is intentional: the user interface stays simple, while firmware or permission problems remain visible.

## Automatic recovery after reboot

The app listens for:

- `LOCKED_BOOT_COMPLETED`
- `BOOT_COMPLETED`
- `USER_UNLOCKED`
- `MY_PACKAGE_REPLACED`

For each event, it immediately checks both ADB modes and sets any missing value. It also schedules retries after 10, 30, 60, 120 and 300 seconds so that recovery still works when BYD services initialise late.

The optional rescue loop in the three-dot menu repeats the same checks once per second for three minutes. It is primarily a diagnostic and recovery aid; normal use should not require it.

## BYD Wireless ADB and `wiress`

The official BYD app writes:

```text
persist.sys.adb.wiress.enable=true
sys.connect.adb.wiress=1
```

The longer string `persist.sys.adb.debug.wiress.enable` appears in an official log message but is not the property actually written.

“Wireless ADB” here means BYD's ADB-over-network mode. The app does not change the Wi-Fi country code, replace system components or force the Wi-Fi radio on.

## Verify through ADB

```bash
adb shell settings get global adb_enabled
adb shell getprop persist.sys.adb.wiress.enable
adb shell getprop sys.connect.adb.wiress
adb shell getprop init.svc.adbd
adb shell getprop service.adb.tcp.port
```

Expected enabled values for the first three commands are `1`, `true` and `1`.

## Safety and privacy

- no root required
- no patched or replaced system APKs
- no temporary country-code changes
- no `INTERNET` permission
- no analytics, telemetry or advertising
- no vehicle-control APIs
- no location access
- standard ADB changes only `Settings.Global.adb_enabled`
- Wireless ADB attempts only the two properties used by the official BYD app

The app is intentionally a normal sideloaded APK rather than a modified system component.

## Limitations

- A factory reset normally removes the app and its granted permission.
- A major firmware update may revoke permissions, replace the Android user profile or change BYD's ADB implementation.
- `WRITE_SECURE_SETTINGS` enables the standard ADB write but does not guarantee permission to modify persistent system properties.
- Firmware or SELinux may reject the Wireless ADB property writes. The status box reports the actual before/after values.
- Use at your own risk and test only while parked.

## Build from source

Install Android Studio with Android SDK Platform 34 and Build Tools 34.0.0, then open the repository folder. Command-line builds use the included Gradle wrapper and require JDK 11 or newer; JDK 17 is recommended.

Debug builds:

```bash
./gradlew assembleModernDebug
./gradlew assembleAndroid10Debug
```

Release builds:

```bash
./gradlew assembleModernRelease
./gradlew assembleAndroid10Release
```

Debug builds use the separate package `de.tozzi.bydadbkeeperdiag.debug`, so they can be installed alongside the release app.

Unsigned release APKs are produced when `keystore.properties` is absent. For update-compatible signed releases, copy `keystore.properties.example` to `keystore.properties` and point it to the private PKCS#12 signing key. Never commit the private key, passwords or the real properties file.

The GitHub Actions workflow is manual only and does not run automatically on pushes or pull requests.

## Project status

Version 1.4.0 is based on the field-tested 1.3.1 release. The project is licensed under the MIT License and is not affiliated with or endorsed by BYD.

See also [CHANGELOG.md](CHANGELOG.md).
