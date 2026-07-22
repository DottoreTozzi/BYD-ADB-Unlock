# BYD ADB Rescue

Unofficial recovery utility for Android-based BYD infotainment systems. It restores the global Android setting `adb_enabled=1` after an infotainment reboot and offers a controlled three-minute rescue loop for testing.
Right now it is hard coded to German language, since this is the first proof-of-concept release.
But since it is quite self-explanatory and usually won't need to be opened more than once, this should not cause any problems for now,

## Proven setup

The modern build has been tested on:

- BYD ATTO 3 EVO
- head unit `BYD100F`
- Android 14 / API 34
- active Android user 10
- normal infotainment reboot

After reboot, the app's boot receiver scheduled and executed retry alarms, `adb_enabled` returned to `1`, `adbd` was running, and TCP port `5555` was reachable again.

## Builds

One source tree produces two APK variants:

| Variant | Minimum Android | Target SDK | Gradle task |
|---|---:|---:|---|
| `modern` | Android 8.0 / API 26 | API 34 | `assembleModernRelease` |
| `android10` | Android 8.0 / API 26 | API 29 | `assembleAndroid10Release` |

The Android 10 build uses the same code and package name. It targets API 29 conservatively for older BYD head units. Android 10 itself is API 29.

## Security properties

- no `INTERNET` permission
- no analytics or telemetry
- no vehicle-control APIs
- only writes `Settings.Global` keys
- primary key: `adb_enabled`
- temporary diagnostic keys use the prefix `de_tozzi_bydadbkeeperdiag_`

## Requirements

You need working ADB access at least once. The privileged permission cannot be granted from the app UI:

```bash
adb shell pm grant --user 0 \
  de.tozzi.bydadbkeeperdiag \
  android.permission.WRITE_SECURE_SETTINGS

adb shell pm grant --user 10 \
  de.tozzi.bydadbkeeperdiag \
  android.permission.WRITE_SECURE_SETTINGS
```

Replace user `10` with the result of:

```bash
adb shell am get-current-user
```

## Build

Install Android Studio with Android SDK Platform 34 and Build Tools 34.0.0, then open this folder. Command-line builds use the included Gradle wrapper:

```bash
./gradlew assembleModernDebug
./gradlew assembleAndroid10Debug
```

Release builds:

```bash
./gradlew assembleModernRelease
./gradlew assembleAndroid10Release
```

Debug builds use the separate package `de.tozzi.bydadbkeeperdiag.debug`, so they can be installed alongside the field-tested release app. Grant the permission to that debug package when testing:

```bash
adb shell pm grant --user 10 \
  de.tozzi.bydadbkeeperdiag.debug \
  android.permission.WRITE_SECURE_SETTINGS
```

Unsigned release APKs are produced when `keystore.properties` is absent. To create update-compatible signed releases, copy `keystore.properties.example` to `keystore.properties` and point it to the private PKCS#12 signing key. Never commit the private key or passwords.

## Install

```bash
## Installation

Download the APK appropriate for your BYD system from the
[Releases](../../releases) page:

- `BYD-ADB-Unlock-Android-10-v1.3.1.apk` — older Android 10 systems
- `BYD-ADB-Unlock-Android-14-v1.3.1.apk` — current Android 14 systems

Install the APK using ADB:

```bash
adb install BYD-ADB-Unlock-Android-14-v1.3.1.apk

To update an existing installation, use the -r switch:
adb install -r BYD-ADB-Unlock-Android-14-v1.3.1.apk

If this doesn't work, use --no-streaming as an argument:
adb install --no-streaming [-r] BYD-ADB-Unlock-Android-14-v1.3.1.apk

You should see "success" on the command line prompt.

```


## How it works

The app listens for:

- `LOCKED_BOOT_COMPLETED`
- `BOOT_COMPLETED`
- `USER_UNLOCKED`
- `MY_PACKAGE_REPLACED`

On receipt, it writes `Settings.Global.adb_enabled=1` immediately and schedules inexact wake-up retries after 10, 30, 60, 120, and 300 seconds. The manual rescue mode repeats the same write once per second for three minutes and exposes progress through diagnostic `Settings.Global` keys.

## Important limitations

- A factory reset will normally remove the app and its granted permission.
- A firmware update may revoke permissions, replace the user profile, or alter BYD's ADB implementation.
- This utility cannot create initial ADB access; it preserves or restores access after it has already been enabled and authorized.
- Test only while parked. Use at your own risk.

## Project status

Version 1.3.0 is the first field-tested release. It is not affiliated with or endorsed by BYD.

See [German documentation](docs/README.de.md) and [CHANGELOG.md](CHANGELOG.md).
