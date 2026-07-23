# BYD ADB Rescue

[English](README.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | **Español** | [Français](README.fr.md)

BYD ADB Rescue es una utilidad de recuperación no oficial y de código abierto para sistemas de infoentretenimiento BYD basados en Android. La versión 1.4 comprueba y restablece los dos modos ADB utilizados por el software BYD actual:

- ADB estándar de Android mediante `Settings.Global.adb_enabled=1`
- BYD Wireless ADB mediante `persist.sys.adb.wiress.enable=true` y `sys.connect.adb.wiress=1`

La palabra deliberadamente mal escrita `wiress` es utilizada por la propia BYD. Las dos propiedades se obtuvieron del APK oficial `BydDevelopmentTools` para la unidad principal `BYD100F`.

## Objetivo

La aplicación está diseñada para una tarea sencilla: instalarla mientras ADB está disponible, conceder el permiso necesario, abrirla una vez y pulsar un único botón. Después, el receptor de arranque comprueba ambos modos ADB tras los reinicios del infoentretenimiento y restablece automáticamente los valores que falten.

La pantalla principal contiene:

- un panel grande de estado y diagnóstico
- un botón **Activar ambos modos ADB**
- un menú de tres puntos para actualizar el estado y ejecutar el ciclo de rescate opcional de tres minutos

La interfaz sigue el idioma del sistema Android y está disponible en inglés, alemán, italiano, español y francés.

## Configuración comprobada

La recuperación estándar mediante `adb_enabled` se ha probado en:

- BYD ATTO 3 EVO
- unidad principal `BYD100F`
- Android 14 / API 34
- usuario Android activo 10
- reinicio normal del infoentretenimiento

Después del reinicio, la aplicación restableció `adb_enabled=1`; `adbd` y el puerto TCP `5555` volvieron a estar disponibles.

La ruta BYD Wireless ADB usa exactamente las propiedades que escribe la aplicación oficial de BYD. Aun así, un APK instalado mediante sideload puede no tener permiso para modificar propiedades del sistema debido al firmware o a SELinux. Por eso la aplicación vuelve a leer cada valor y muestra el resultado real en lugar de dar por hecho que la operación se realizó correctamente.

## Requisitos previos

- Para la instalación inicial, ADB debe estar ya activado y autorizado en el vehículo.
- `adb` debe estar disponible en el ordenador utilizado para la instalación.
- Debe elegirse el APK correspondiente a la generación del sistema de infoentretenimiento.
- La instalación y las pruebas deben realizarse con el vehículo estacionado.

Esta utilidad no puede crear el acceso ADB inicial. Conserva o restablece un acceso que ya se había activado.

## Compilaciones

| Variante APK | Sistema previsto | Target SDK | Tarea Gradle |
|---|---|---:|---|
| `modern` | sistemas BYD actuales con Android 14 | 34 | `assembleModernRelease` |
| `android10` | sistemas BYD anteriores con Android 10 | 29 | `assembleAndroid10Release` |

Ambas variantes requieren como mínimo Android 8.0 / API 26.

## 1. Instalar el APK

Descarga el APK adecuado desde la página de [Releases](../../releases):

- `BYD-ADB-Unlock-Android-14-v1.4.0.apk` — sistemas Android 14 actuales
- `BYD-ADB-Unlock-Android-10-v1.4.0.apk` — sistemas Android 10 anteriores

Instala primero el APK:

```bash
adb install BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

Para actualizar una instalación existente:

```bash
adb install -r BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

Si falla la instalación en streaming:

```bash
adb install --no-streaming -r BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

Una instalación correcta termina con `Success`.

## 2. Conceder el permiso después de la instalación

La aplicación no puede concederse a sí misma `WRITE_SECURE_SETTINGS`. Primero averigua el usuario Android activo:

```bash
adb shell am get-current-user
```

Después concede el permiso al usuario 0 y al usuario activo. Sustituye `10` si el vehículo muestra otro ID de usuario:

```bash
adb shell pm grant --user 0 \
  de.tozzi.bydadbkeeperdiag \
  android.permission.WRITE_SECURE_SETTINGS

adb shell pm grant --user 10 \
  de.tozzi.bydadbkeeperdiag \
  android.permission.WRITE_SECURE_SETTINGS
```

Para una compilación de depuración utiliza el paquete `de.tozzi.bydadbkeeperdiag.debug`.

## 3. Abrir la aplicación una vez

Abre **BYD ADB Rescue** y pulsa **Activar ambos modos ADB**.

El primer inicio es importante porque Android mantiene las aplicaciones recién instaladas en estado detenido hasta que se abren. Solo después de ese primer inicio la aplicación puede recibir los broadcasts de arranque necesarios para la recuperación automática.

El panel de estado muestra:

- disparador, ID de usuario y UID de la aplicación
- si se ha concedido `WRITE_SECURE_SETTINGS`
- valor antes del intento
- si era necesario escribir
- si se aceptó la llamada de escritura
- valor leído de nuevo después del intento

Esta salida de diagnóstico es deliberada: la interfaz permanece sencilla y, al mismo tiempo, los problemas de firmware o permisos siguen siendo visibles.

## Recuperación automática después del reinicio

La aplicación responde a:

- `LOCKED_BOOT_COMPLETED`
- `BOOT_COMPLETED`
- `USER_UNLOCKED`
- `MY_PACKAGE_REPLACED`

En cada evento comprueba inmediatamente ambos modos ADB y establece los valores que falten. También programa nuevos intentos a los 10, 30, 60, 120 y 300 segundos para que la recuperación funcione aunque los servicios de BYD se inicialicen con retraso.

El ciclo de rescate opcional del menú de tres puntos repite las mismas comprobaciones una vez por segundo durante tres minutos. Está pensado principalmente para diagnóstico y recuperación puntual; no debería ser necesario durante el uso normal.

## BYD Wireless ADB y `wiress`

La aplicación oficial de BYD escribe:

```text
persist.sys.adb.wiress.enable=true
sys.connect.adb.wiress=1
```

La cadena más larga `persist.sys.adb.debug.wiress.enable` aparece en un mensaje de registro oficial, pero no es la propiedad que realmente se escribe.

Aquí “Wireless ADB” significa el modo ADB por red de BYD. La aplicación no cambia el código de país Wi-Fi, no sustituye componentes del sistema y no fuerza el encendido de la radio Wi-Fi.

## Verificación mediante ADB

```bash
adb shell settings get global adb_enabled
adb shell getprop persist.sys.adb.wiress.enable
adb shell getprop sys.connect.adb.wiress
adb shell getprop init.svc.adbd
adb shell getprop service.adb.tcp.port
```

Cuando están activados, los tres primeros comandos deberían devolver `1`, `true` y `1`.

## Seguridad y privacidad

- no requiere root
- no modifica ni sustituye APK del sistema
- no cambia temporalmente el código de país
- no solicita el permiso `INTERNET`
- no incluye analítica, telemetría ni publicidad
- no utiliza API de control del vehículo
- no accede a la ubicación
- el ADB estándar solo modifica `Settings.Global.adb_enabled`
- Wireless ADB intenta únicamente las dos propiedades usadas por la aplicación oficial de BYD

La aplicación se mantiene deliberadamente como un APK normal instalable mediante ADB y no sustituye componentes del sistema.

## Limitaciones

- Un restablecimiento de fábrica normalmente elimina la aplicación y el permiso concedido.
- Una actualización importante del firmware puede revocar permisos, sustituir el perfil de usuario de Android o cambiar la implementación ADB de BYD.
- `WRITE_SECURE_SETTINGS` permite la escritura del ADB estándar, pero no garantiza permiso para modificar propiedades persistentes del sistema.
- El firmware o SELinux pueden rechazar las escrituras de Wireless ADB. El panel de estado muestra los valores reales antes y después del intento.
- Uso bajo la propia responsabilidad; realizar pruebas únicamente con el vehículo estacionado.

## Compilar desde el código fuente

Instala Android Studio con Android SDK Platform 34 y Build Tools 34.0.0 y abre la carpeta del repositorio. Las compilaciones por línea de comandos usan el Gradle Wrapper incluido y requieren JDK 11 o posterior; se recomienda JDK 17.

Compilaciones de depuración:

```bash
./gradlew assembleModernDebug
./gradlew assembleAndroid10Debug
```

Compilaciones release:

```bash
./gradlew assembleModernRelease
./gradlew assembleAndroid10Release
```

Las compilaciones de depuración usan el paquete independiente `de.tozzi.bydadbkeeperdiag.debug`, por lo que pueden instalarse junto a la aplicación release.

Si no existe `keystore.properties`, se generan APK release sin firmar. Para crear releases firmadas compatibles con actualizaciones, copia `keystore.properties.example` a `keystore.properties` y configura la clave privada PKCS#12. No incluyas nunca en el repositorio la clave privada, las contraseñas ni el archivo properties real.

El workflow de GitHub Actions es únicamente manual y no se ejecuta automáticamente con push o pull request.

## Estado del proyecto

La versión 1.4.0 se basa en la versión 1.3.1 probada en el vehículo. El proyecto se distribuye bajo la licencia MIT y no está afiliado, aprobado ni respaldado por BYD.

Consulta también [CHANGELOG.md](CHANGELOG.md).
