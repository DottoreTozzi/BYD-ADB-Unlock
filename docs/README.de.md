# BYD ADB Rescue – deutsche Kurzanleitung

Die App setzt nach einem Neustart des Infotainments automatisch `Settings.Global.adb_enabled=1` und plant zusätzliche Versuche nach 10, 30, 60, 120 und 300 Sekunden.

## Getestet

- BYD ATTO 3 EVO
- Head Unit `BYD100F`
- Android 14 / API 34
- aktiver Android-Benutzer 10
- normaler Infotainment-Neustart

Nach dem Neustart waren `adb_enabled=1`, der Dienst `adbd` lief und Port `5555` war wieder erreichbar. Die geplanten `RetryReceiver`-Alarme wurden im System nachgewiesen.

## Android-10-Version

Android 10 entspricht API-Level 29. Der Build `android10` verwendet denselben Quellcode, aber `targetSdk 29`.

## Installation

Lade die für dein BYD-System passende APK von der
[Releases](../../releases)-Seite herunter:

- `BYD-ADB-Unlock-Android-10-v1.3.1.apk` — für ältere Android-10-Systeme
- `BYD-ADB-Unlock-Android-14-v1.3.1.apk` — für aktuelle Android-14-Systeme

Installiere die APK über ADB:

```bash
adb install BYD-ADB-Unlock-Android-14-v1.3.1.apk
```

Um eine vorhandene Installation zu aktualisieren, verwende den Schalter `-r`:

```bash
adb install -r BYD-ADB-Unlock-Android-14-v1.3.1.apk
```

Falls dies nicht funktioniert, verwende zusätzlich das Argument `--no-streaming`:

```bash
adb install --no-streaming [-r] BYD-ADB-Unlock-Android-14-v1.3.1.apk
```

Nach erfolgreicher Installation sollte in der Befehlszeile `Success` angezeigt werden.


## Berechtigung

```bash
adb shell am get-current-user
adb shell pm grant --user 0 de.tozzi.bydadbkeeperdiag android.permission.WRITE_SECURE_SETTINGS
adb shell pm grant --user 10 de.tozzi.bydadbkeeperdiag android.permission.WRITE_SECURE_SETTINGS
```

## Grenzen

Ein Werksreset löscht normalerweise App und Berechtigung. Auch ein großes OTA-Update kann Berechtigungen oder das Benutzerprofil verändern. Die App ersetzt keinen initialen ADB-Unlock.
Aber sie kann ihn normalerweise wiederherstellen, solange kein Werksreset gemacht wurde, wodurch auch die App gelöscht würde.
