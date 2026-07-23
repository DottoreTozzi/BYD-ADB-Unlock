# BYD ADB Rescue

[English](README.md) | [Deutsch](README.de.md) | **Italiano** | [Español](README.es.md) | [Français](README.fr.md)

BYD ADB Rescue è un'utilità di ripristino open source non ufficiale per i sistemi di infotainment BYD basati su Android. La versione 1.4 controlla e ripristina entrambe le modalità ADB usate dal software BYD attuale:

- ADB Android standard tramite `Settings.Global.adb_enabled=1`
- BYD Wireless ADB tramite `persist.sys.adb.wiress.enable=true` e `sys.connect.adb.wiress=1`

La grafia volutamente errata `wiress` è usata dalla stessa BYD. Le due proprietà sono state ricavate dall'APK ufficiale `BydDevelopmentTools` per l'unità principale `BYD100F`.

## Scopo

L'app è pensata per un'operazione semplice: installarla mentre ADB è disponibile, concedere il permesso necessario, aprirla una volta e premere un solo pulsante. In seguito il ricevitore di avvio controlla entrambe le modalità ADB dopo ogni riavvio dell'infotainment e ripristina automaticamente i valori mancanti.

La schermata principale contiene:

- un ampio riquadro di stato e diagnostica
- un pulsante **Attiva entrambe le modalità ADB**
- un menu a tre puntini per aggiornare lo stato e avviare il ciclo di recupero opzionale di tre minuti

L'interfaccia segue la lingua di sistema Android ed è disponibile in inglese, tedesco, italiano, spagnolo e francese.

## Configurazione verificata

Il percorso di ripristino standard tramite `adb_enabled` è stato provato sul campo con:

- BYD ATTO 3 EVO
- unità principale `BYD100F`
- Android 14 / API 34
- utente Android attivo 10
- normale riavvio dell'infotainment

Dopo il riavvio l'app ha ripristinato `adb_enabled=1`; `adbd` e la porta TCP `5555` erano nuovamente raggiungibili.

Il percorso BYD Wireless ADB usa esattamente le proprietà scritte dall'app ufficiale BYD. Tuttavia, un APK installato tramite sideload può essere bloccato dai permessi del firmware o da SELinux quando tenta di modificare proprietà di sistema. Per questo l'app rilegge ogni valore e mostra il risultato reale senza presumere che l'operazione sia riuscita.

## Requisiti

- Per l'installazione iniziale ADB deve essere già attivo e autorizzato sul veicolo.
- Sul computer usato per l'installazione deve essere disponibile `adb`.
- Occorre scegliere l'APK adatto alla generazione dell'infotainment.
- Installazione e test devono essere eseguiti a veicolo parcheggiato.

Questa utilità non può creare il primo accesso ADB. Mantiene o ripristina un accesso già abilitato.

## Build disponibili

| Variante APK | Sistema previsto | Target SDK | Task Gradle |
|---|---|---:|---|
| `modern` | sistemi BYD attuali con Android 14 | 34 | `assembleModernRelease` |
| `android10` | sistemi BYD meno recenti con Android 10 | 29 | `assembleAndroid10Release` |

Entrambe le varianti richiedono almeno Android 8.0 / API 26.

## 1. Installare l'APK

Scaricare l'APK appropriato dalla pagina [Releases](../../releases):

- `BYD-ADB-Unlock-Android-14-v1.4.0.apk` — sistemi Android 14 attuali
- `BYD-ADB-Unlock-Android-10-v1.4.0.apk` — sistemi Android 10 meno recenti

Installare prima l'APK:

```bash
adb install BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

Per aggiornare un'installazione esistente:

```bash
adb install -r BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

Se l'installazione in streaming non riesce:

```bash
adb install --no-streaming -r BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

Un'installazione riuscita termina con `Success`.

## 2. Concedere il permesso dopo l'installazione

L'app non può concedersi autonomamente `WRITE_SECURE_SETTINGS`. Individuare prima l'utente Android attivo:

```bash
adb shell am get-current-user
```

Concedere quindi il permesso all'utente 0 e all'utente attivo. Sostituire `10` se il veicolo restituisce un ID utente diverso:

```bash
adb shell pm grant --user 0 \
  de.tozzi.bydadbkeeperdiag \
  android.permission.WRITE_SECURE_SETTINGS

adb shell pm grant --user 10 \
  de.tozzi.bydadbkeeperdiag \
  android.permission.WRITE_SECURE_SETTINGS
```

Per una build di debug usare invece il nome pacchetto `de.tozzi.bydadbkeeperdiag.debug`.

## 3. Aprire l'app una volta

Aprire **BYD ADB Rescue** e premere **Attiva entrambe le modalità ADB**.

Il primo avvio è importante perché Android mantiene le app appena installate in stato arrestato finché non vengono aperte. Solo dopo il primo avvio l'app può ricevere i broadcast di boot necessari al ripristino automatico.

Il riquadro di stato mostra:

- trigger, ID utente e UID dell'app
- presenza del permesso `WRITE_SECURE_SETTINGS`
- valore prima del tentativo
- se la scrittura era necessaria
- se la chiamata di scrittura è stata accettata
- valore riletto dopo il tentativo

Questa diagnostica è intenzionale: l'interfaccia rimane semplice, mentre eventuali problemi di firmware o permessi restano visibili.

## Ripristino automatico dopo il riavvio

L'app reagisce a:

- `LOCKED_BOOT_COMPLETED`
- `BOOT_COMPLETED`
- `USER_UNLOCKED`
- `MY_PACKAGE_REPLACED`

A ogni evento controlla immediatamente entrambe le modalità ADB e imposta i valori mancanti. Pianifica inoltre nuovi tentativi dopo 10, 30, 60, 120 e 300 secondi, così il ripristino funziona anche quando i servizi BYD si inizializzano in ritardo.

Il ciclo di recupero opzionale nel menu a tre puntini ripete gli stessi controlli una volta al secondo per tre minuti. È soprattutto uno strumento di diagnostica e recupero mirato; nell'uso normale non dovrebbe essere necessario.

## BYD Wireless ADB e `wiress`

L'app ufficiale BYD scrive:

```text
persist.sys.adb.wiress.enable=true
sys.connect.adb.wiress=1
```

La stringa più lunga `persist.sys.adb.debug.wiress.enable` compare in un messaggio di log ufficiale, ma non è la proprietà realmente scritta.

Qui “Wireless ADB” indica la modalità ADB di BYD tramite rete. L'app non modifica il codice paese Wi-Fi, non sostituisce componenti di sistema e non forza l'accensione della radio Wi-Fi.

## Verifica tramite ADB

```bash
adb shell settings get global adb_enabled
adb shell getprop persist.sys.adb.wiress.enable
adb shell getprop sys.connect.adb.wiress
adb shell getprop init.svc.adbd
adb shell getprop service.adb.tcp.port
```

Quando attive, le prime tre voci dovrebbero restituire rispettivamente `1`, `true` e `1`.

## Sicurezza e privacy

- nessun root richiesto
- nessun APK di sistema modificato o sostituito
- nessuna modifica temporanea del codice paese
- nessun permesso `INTERNET`
- nessuna analisi, telemetria o pubblicità
- nessuna API di controllo del veicolo
- nessun accesso alla posizione
- ADB standard modifica soltanto `Settings.Global.adb_enabled`
- Wireless ADB tenta esclusivamente le due proprietà usate dall'app ufficiale BYD

L'app resta volutamente un normale APK installabile tramite ADB e non sostituisce alcun componente di sistema.

## Limitazioni

- Un ripristino di fabbrica normalmente rimuove l'app e il permesso concesso.
- Un importante aggiornamento firmware può revocare permessi, sostituire il profilo utente Android o modificare l'implementazione ADB di BYD.
- `WRITE_SECURE_SETTINGS` consente la scrittura ADB standard, ma non garantisce il permesso di modificare proprietà di sistema persistenti.
- Firmware o SELinux possono rifiutare le scritture Wireless ADB. Il riquadro di stato mostra i valori reali prima e dopo il tentativo.
- Uso a proprio rischio; eseguire i test soltanto a veicolo parcheggiato.

## Compilazione dal sorgente

Installare Android Studio con Android SDK Platform 34 e Build Tools 34.0.0, quindi aprire la cartella del repository. Le build da riga di comando usano il Gradle Wrapper incluso e richiedono JDK 11 o successivo; è consigliato JDK 17.

Build di debug:

```bash
./gradlew assembleModernDebug
./gradlew assembleAndroid10Debug
```

Build release:

```bash
./gradlew assembleModernRelease
./gradlew assembleAndroid10Release
```

Le build di debug usano il pacchetto separato `de.tozzi.bydadbkeeperdiag.debug` e possono quindi essere installate insieme all'app release.

Se `keystore.properties` non è presente vengono prodotti APK release non firmati. Per release firmate compatibili con gli aggiornamenti, copiare `keystore.properties.example` in `keystore.properties` e indicare la chiave privata PKCS#12. Non includere mai nel repository la chiave privata, le password o il vero file properties.

Il workflow GitHub Actions è solo manuale e non parte automaticamente con push o pull request.

## Stato del progetto

La versione 1.4.0 deriva dalla release 1.3.1 verificata sul veicolo. Il progetto è distribuito con licenza MIT e non è affiliato, approvato o supportato da BYD.

Vedere anche [CHANGELOG.md](CHANGELOG.md).
