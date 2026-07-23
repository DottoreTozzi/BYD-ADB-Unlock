# BYD ADB Rescue

[English](README.md) | **Deutsch** | [Italiano](README.it.md) | [Español](README.es.md) | [Français](README.fr.md)

BYD ADB Rescue ist ein inoffizielles Open-Source-Rettungsprogramm für Android-basierte BYD-Infotainmentsysteme. Version 1.4 prüft und reaktiviert beide von der aktuellen BYD-Software verwendeten ADB-Modi:

- Standard-ADB über `Settings.Global.adb_enabled=1`
- BYD Wireless ADB über `persist.sys.adb.wiress.enable=true` und `sys.connect.adb.wiress=1`

Die absichtlich falsch wirkende Schreibweise `wiress` stammt von BYD selbst. Die beiden Properties wurden aus der offiziellen `BydDevelopmentTools`-APK für die Head Unit `BYD100F` abgeleitet.

## Zweck

Die App ist für eine einfache Aufgabe gedacht: installieren, solange ADB erreichbar ist, die erforderliche Berechtigung vergeben, einmal öffnen und einen einzigen Knopf drücken. Danach prüft der Boot-Receiver bei Neustarts des Infotainments beide ADB-Modi und stellt fehlende Werte automatisch wieder her.

Die Hauptansicht enthält:

- ein großes Status- und Diagnosefeld
- eine Schaltfläche **Beide ADB-Modi aktivieren**
- ein Drei-Punkte-Menü zum Aktualisieren des Status und für den optionalen dreiminütigen Rettungsmodus

Die Oberfläche folgt der Android-Systemsprache und steht auf Deutsch, Englisch, Italienisch, Spanisch und Französisch zur Verfügung.

## Getestete Konfiguration

Der Standard-Rettungsweg über `adb_enabled` wurde erfolgreich getestet auf:

- BYD ATTO 3 EVO
- Head Unit `BYD100F`
- Android 14 / API 34
- aktivem Android-Benutzer 10
- normalem Neustart des Infotainments

Nach dem Neustart stellte die App `adb_enabled=1` wieder her; `adbd` und TCP-Port `5555` waren erneut erreichbar.

Der BYD-Wireless-ADB-Pfad verwendet genau die Properties, die auch die offizielle BYD-App schreibt. Eine per ADB installierte App kann durch Firmware-Berechtigungen oder SELinux trotzdem am Schreiben von System-Properties gehindert werden. Deshalb liest die App jeden Wert anschließend erneut aus und zeigt das tatsächliche Ergebnis, statt Erfolg nur anzunehmen.

## Voraussetzungen

- Für die Erstinstallation muss ADB im Fahrzeug bereits aktiviert und autorisiert sein.
- Auf dem Installationsrechner muss `adb` verfügbar sein.
- Die APK muss zur Generation des Infotainments passen.
- Installation und Tests nur bei geparktem Fahrzeug durchführen.

Die App kann keinen initialen ADB-Zugang erzeugen. Sie erhält oder reaktiviert einen bereits eingerichteten Zugang.

## Builds

| APK-Variante | Vorgesehenes System | Target SDK | Gradle-Task |
|---|---|---:|---|
| `modern` | aktuelle BYD-Systeme mit Android 14 | 34 | `assembleModernRelease` |
| `android10` | ältere BYD-Systeme mit Android 10 | 29 | `assembleAndroid10Release` |

Beide Varianten benötigen mindestens Android 8.0 / API 26.

## 1. APK installieren

Lade die passende APK von der [Releases](../../releases)-Seite herunter:

- `BYD-ADB-Unlock-Android-14-v1.4.0.apk` — für aktuelle Android-14-Systeme
- `BYD-ADB-Unlock-Android-10-v1.4.0.apk` — für ältere Android-10-Systeme

Installiere zuerst die APK:

```bash
adb install BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

Zum Aktualisieren einer vorhandenen Installation:

```bash
adb install -r BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

Falls die Streaming-Installation fehlschlägt:

```bash
adb install --no-streaming -r BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

Eine erfolgreiche Installation endet mit `Success`.

## 2. Berechtigung nach der Installation vergeben

Die App kann sich `WRITE_SECURE_SETTINGS` nicht selbst erteilen. Ermittle zunächst den aktiven Android-Benutzer:

```bash
adb shell am get-current-user
```

Vergib die Berechtigung anschließend an Benutzer 0 und an den aktiven Benutzer. Ersetze `10`, falls das Fahrzeug eine andere Benutzer-ID meldet:

```bash
adb shell pm grant --user 0 \
  de.tozzi.bydadbkeeperdiag \
  android.permission.WRITE_SECURE_SETTINGS

adb shell pm grant --user 10 \
  de.tozzi.bydadbkeeperdiag \
  android.permission.WRITE_SECURE_SETTINGS
```

Bei einem Debug-Build lautet der Paketname stattdessen `de.tozzi.bydadbkeeperdiag.debug`.

## 3. App einmal öffnen

Öffne **BYD ADB Rescue** und drücke **Beide ADB-Modi aktivieren**.

Der erste Start ist wichtig, weil Android neu installierte Apps bis zum ersten Öffnen im gestoppten Zustand hält. Erst danach kann die App die für die automatische Wiederherstellung benötigten Boot-Broadcasts empfangen.

Das Statusfeld zeigt:

- Trigger, Benutzer-ID und App-UID
- ob `WRITE_SECURE_SETTINGS` vergeben wurde
- Wert vor dem Versuch
- ob ein Schreibvorgang nötig war
- ob der Schreibaufruf akzeptiert wurde
- danach erneut ausgelesenen Wert

Diese Diagnoseausgabe ist beabsichtigt: Die Bedienung bleibt einfach, während Firmware- oder Berechtigungsprobleme sichtbar bleiben.

## Automatische Wiederherstellung nach einem Neustart

Die App reagiert auf:

- `LOCKED_BOOT_COMPLETED`
- `BOOT_COMPLETED`
- `USER_UNLOCKED`
- `MY_PACKAGE_REPLACED`

Bei jedem Ereignis prüft sie sofort beide ADB-Modi und setzt fehlende Werte. Zusätzlich folgen Wiederholungsversuche nach 10, 30, 60, 120 und 300 Sekunden, damit die Wiederherstellung auch funktioniert, wenn BYD-Dienste verspätet starten.

Der optionale Rettungsmodus im Drei-Punkte-Menü wiederholt dieselbe Prüfung drei Minuten lang einmal pro Sekunde. Er dient vor allem der Diagnose und gezielten Wiederherstellung; im normalen Betrieb sollte er nicht nötig sein.

## BYD Wireless ADB und `wiress`

Die offizielle BYD-App schreibt:

```text
persist.sys.adb.wiress.enable=true
sys.connect.adb.wiress=1
```

Die längere Zeichenkette `persist.sys.adb.debug.wiress.enable` erscheint in einer offiziellen Logmeldung, ist aber nicht das tatsächlich geschriebene Property.

„Wireless ADB“ bezeichnet hier BYDs ADB-Verbindung über das Netzwerk. Die App verändert weder den WLAN-Ländercode noch Systemkomponenten und erzwingt auch kein Einschalten des WLAN-Funkmoduls.

## Kontrolle per ADB

```bash
adb shell settings get global adb_enabled
adb shell getprop persist.sys.adb.wiress.enable
adb shell getprop sys.connect.adb.wiress
adb shell getprop init.svc.adbd
adb shell getprop service.adb.tcp.port
```

Für die ersten drei Befehle werden im aktivierten Zustand die Werte `1`, `true` und `1` erwartet.

## Sicherheit und Datenschutz

- kein Root erforderlich
- keine gepatchten oder ausgetauschten System-APKs
- keine vorübergehenden Änderungen des Ländercodes
- keine `INTERNET`-Berechtigung
- keine Analyse, Telemetrie oder Werbung
- keine Fahrzeugsteuerungs-APIs
- kein Standortzugriff
- Standard-ADB verändert nur `Settings.Global.adb_enabled`
- Wireless ADB versucht ausschließlich die zwei von der offiziellen BYD-App verwendeten Properties zu setzen

Die App bleibt bewusst eine normale, per ADB installierbare APK und ersetzt keine Systemkomponente.

## Einschränkungen

- Ein Werksreset entfernt normalerweise die App und die erteilte Berechtigung.
- Ein größeres Firmware-Update kann Berechtigungen widerrufen, das Android-Benutzerprofil ersetzen oder BYDs ADB-Implementierung verändern.
- `WRITE_SECURE_SETTINGS` ermöglicht den Standard-ADB-Schreibvorgang, garantiert aber keine Berechtigung zum Ändern persistenter System-Properties.
- Firmware oder SELinux können die Wireless-ADB-Schreibversuche ablehnen. Das Statusfeld zeigt die tatsächlichen Vorher-/Nachher-Werte.
- Verwendung auf eigenes Risiko und Tests nur bei geparktem Fahrzeug.

## Aus dem Quellcode bauen

Installiere Android Studio mit Android SDK Platform 34 und Build Tools 34.0.0 und öffne anschließend den Repository-Ordner. Builds über die Kommandozeile verwenden den enthaltenen Gradle Wrapper und benötigen mindestens JDK 11; empfohlen wird JDK 17.

Debug-Builds:

```bash
./gradlew assembleModernDebug
./gradlew assembleAndroid10Debug
```

Release-Builds:

```bash
./gradlew assembleModernRelease
./gradlew assembleAndroid10Release
```

Debug-Builds verwenden das separate Paket `de.tozzi.bydadbkeeperdiag.debug` und können daher parallel zur Release-App installiert werden.

Fehlt `keystore.properties`, werden unsignierte Release-APKs erzeugt. Für update-kompatible signierte Releases kopiere `keystore.properties.example` nach `keystore.properties` und verweise dort auf den privaten PKCS#12-Signaturschlüssel. Privaten Schlüssel, Passwörter und die echte Properties-Datei niemals committen.

Der GitHub-Actions-Workflow lässt sich nur manuell starten und läuft nicht automatisch bei Pushes oder Pull Requests.

## Projektstatus

Version 1.4.0 basiert auf dem im Fahrzeug getesteten Release 1.3.1. Das Projekt steht unter der MIT-Lizenz und ist weder mit BYD verbunden noch von BYD unterstützt oder freigegeben.

Siehe auch [CHANGELOG.md](CHANGELOG.md).
