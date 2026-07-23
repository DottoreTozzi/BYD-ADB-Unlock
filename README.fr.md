# BYD ADB Rescue

[English](README.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [Español](README.es.md) | **Français**

BYD ADB Rescue est un utilitaire de récupération non officiel et open source destiné aux systèmes d'infodivertissement BYD basés sur Android. La version 1.4 vérifie et restaure les deux modes ADB utilisés par le logiciel BYD actuel :

- ADB Android standard via `Settings.Global.adb_enabled=1`
- BYD Wireless ADB via `persist.sys.adb.wiress.enable=true` et `sys.connect.adb.wiress=1`

Le mot volontairement mal orthographié `wiress` est utilisé par BYD elle-même. Les deux propriétés proviennent de l'APK officiel `BydDevelopmentTools` destiné à l'unité principale `BYD100F`.

## Objectif

L'application est conçue pour une tâche simple : l'installer tant que l'accès ADB est disponible, accorder l'autorisation nécessaire, l'ouvrir une fois et appuyer sur un seul bouton. Ensuite, le récepteur de démarrage vérifie les deux modes ADB après chaque redémarrage de l'infodivertissement et restaure automatiquement les valeurs manquantes.

L'écran principal contient :

- un grand panneau d'état et de diagnostic
- un bouton **Activer les deux modes ADB**
- un menu à trois points pour actualiser l'état et lancer la boucle de secours facultative de trois minutes

L'interface suit la langue du système Android et est disponible en anglais, allemand, italien, espagnol et français.

## Configuration vérifiée

Le mécanisme standard de récupération via `adb_enabled` a été testé sur :

- BYD ATTO 3 EVO
- unité principale `BYD100F`
- Android 14 / API 34
- utilisateur Android actif 10
- redémarrage normal de l'infodivertissement

Après le redémarrage, l'application a rétabli `adb_enabled=1` ; `adbd` et le port TCP `5555` étaient de nouveau accessibles.

Le mécanisme BYD Wireless ADB utilise exactement les propriétés écrites par l'application officielle de BYD. Un APK installé manuellement peut néanmoins être empêché de modifier des propriétés système par les autorisations du firmware ou par SELinux. L'application relit donc chaque valeur et affiche le résultat réel au lieu de supposer que l'opération a réussi.

## Prérequis

- Pour l'installation initiale, ADB doit déjà être activé et autorisé sur le véhicule.
- `adb` doit être disponible sur l'ordinateur utilisé pour l'installation.
- Il faut choisir l'APK correspondant à la génération du système d'infodivertissement.
- L'installation et les tests doivent être effectués véhicule à l'arrêt.

Cet utilitaire ne peut pas créer le premier accès ADB. Il conserve ou restaure un accès déjà activé.

## Builds disponibles

| Variante APK | Système prévu | Target SDK | Tâche Gradle |
|---|---|---:|---|
| `modern` | systèmes BYD actuels sous Android 14 | 34 | `assembleModernRelease` |
| `android10` | anciens systèmes BYD sous Android 10 | 29 | `assembleAndroid10Release` |

Les deux variantes nécessitent au minimum Android 8.0 / API 26.

## 1. Installer l'APK

Téléchargez l'APK approprié depuis la page [Releases](../../releases) :

- `BYD-ADB-Unlock-Android-14-v1.4.0.apk` — systèmes Android 14 actuels
- `BYD-ADB-Unlock-Android-10-v1.4.0.apk` — anciens systèmes Android 10

Installez d'abord l'APK :

```bash
adb install BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

Pour mettre à jour une installation existante :

```bash
adb install -r BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

Si l'installation en streaming échoue :

```bash
adb install --no-streaming -r BYD-ADB-Unlock-Android-14-v1.4.0.apk
```

Une installation réussie se termine par `Success`.

## 2. Accorder l'autorisation après l'installation

L'application ne peut pas s'accorder elle-même `WRITE_SECURE_SETTINGS`. Identifiez d'abord l'utilisateur Android actif :

```bash
adb shell am get-current-user
```

Accordez ensuite l'autorisation à l'utilisateur 0 et à l'utilisateur actif. Remplacez `10` si le véhicule indique un autre identifiant utilisateur :

```bash
adb shell pm grant --user 0 \
  de.tozzi.bydadbkeeperdiag \
  android.permission.WRITE_SECURE_SETTINGS

adb shell pm grant --user 10 \
  de.tozzi.bydadbkeeperdiag \
  android.permission.WRITE_SECURE_SETTINGS
```

Pour une build de débogage, utilisez plutôt le nom de paquet `de.tozzi.bydadbkeeperdiag.debug`.

## 3. Ouvrir l'application une fois

Ouvrez **BYD ADB Rescue** et appuyez sur **Activer les deux modes ADB**.

Le premier lancement est important, car Android maintient les applications nouvellement installées dans un état arrêté jusqu'à leur première ouverture. Ce n'est qu'après ce lancement que l'application peut recevoir les broadcasts de démarrage nécessaires à la récupération automatique.

Le panneau d'état affiche :

- le déclencheur, l'identifiant utilisateur et l'UID de l'application
- si `WRITE_SECURE_SETTINGS` est accordé
- la valeur avant la tentative
- si une écriture était nécessaire
- si l'appel d'écriture a été accepté
- la valeur relue après la tentative

Cette sortie de diagnostic est volontaire : l'interface reste simple, tandis que les problèmes de firmware ou d'autorisation restent visibles.

## Récupération automatique après redémarrage

L'application réagit à :

- `LOCKED_BOOT_COMPLETED`
- `BOOT_COMPLETED`
- `USER_UNLOCKED`
- `MY_PACKAGE_REPLACED`

À chaque événement, elle vérifie immédiatement les deux modes ADB et définit les valeurs manquantes. Elle programme également de nouvelles tentatives après 10, 30, 60, 120 et 300 secondes afin que la récupération fonctionne même si les services BYD démarrent tardivement.

La boucle de secours facultative du menu à trois points répète les mêmes vérifications une fois par seconde pendant trois minutes. Elle sert principalement au diagnostic et à une récupération ciblée ; elle ne devrait pas être nécessaire en utilisation normale.

## BYD Wireless ADB et `wiress`

L'application officielle de BYD écrit :

```text
persist.sys.adb.wiress.enable=true
sys.connect.adb.wiress=1
```

La chaîne plus longue `persist.sys.adb.debug.wiress.enable` apparaît dans un message de journal officiel, mais ce n'est pas la propriété réellement écrite.

Ici, « Wireless ADB » désigne le mode ADB réseau de BYD. L'application ne modifie pas le code pays Wi-Fi, ne remplace aucun composant système et ne force pas l'activation de la radio Wi-Fi.

## Vérification via ADB

```bash
adb shell settings get global adb_enabled
adb shell getprop persist.sys.adb.wiress.enable
adb shell getprop sys.connect.adb.wiress
adb shell getprop init.svc.adbd
adb shell getprop service.adb.tcp.port
```

Lorsqu'ils sont activés, les trois premiers éléments doivent renvoyer `1`, `true` et `1`.

## Sécurité et confidentialité

- aucun root requis
- aucun APK système modifié ou remplacé
- aucune modification temporaire du code pays
- aucune autorisation `INTERNET`
- aucune analyse, télémétrie ou publicité
- aucune API de contrôle du véhicule
- aucun accès à la position
- l'ADB standard ne modifie que `Settings.Global.adb_enabled`
- Wireless ADB tente uniquement les deux propriétés utilisées par l'application officielle de BYD

L'application reste volontairement un APK normal installable via ADB et ne remplace aucun composant système.

## Limites

- Une réinitialisation d'usine supprime normalement l'application et l'autorisation accordée.
- Une mise à jour majeure du firmware peut révoquer des autorisations, remplacer le profil utilisateur Android ou modifier l'implémentation ADB de BYD.
- `WRITE_SECURE_SETTINGS` permet l'écriture ADB standard, mais ne garantit pas l'autorisation de modifier des propriétés système persistantes.
- Le firmware ou SELinux peuvent refuser les écritures Wireless ADB. Le panneau d'état affiche les valeurs réelles avant et après la tentative.
- Utilisation à vos risques et périls ; effectuez les tests uniquement véhicule à l'arrêt.

## Compiler depuis les sources

Installez Android Studio avec Android SDK Platform 34 et Build Tools 34.0.0, puis ouvrez le dossier du dépôt. Les builds en ligne de commande utilisent le Gradle Wrapper inclus et nécessitent JDK 11 ou une version ultérieure ; JDK 17 est recommandé.

Builds de débogage :

```bash
./gradlew assembleModernDebug
./gradlew assembleAndroid10Debug
```

Builds release :

```bash
./gradlew assembleModernRelease
./gradlew assembleAndroid10Release
```

Les builds de débogage utilisent le paquet séparé `de.tozzi.bydadbkeeperdiag.debug` et peuvent donc être installées en parallèle de l'application release.

Lorsque `keystore.properties` est absent, des APK release non signés sont produits. Pour créer des releases signées compatibles avec les mises à jour, copiez `keystore.properties.example` vers `keystore.properties` et indiquez la clé privée PKCS#12. Ne validez jamais dans le dépôt la clé privée, les mots de passe ou le véritable fichier properties.

Le workflow GitHub Actions est uniquement manuel et ne s'exécute pas automatiquement lors des push ou pull requests.

## État du projet

La version 1.4.0 est basée sur la release 1.3.1 testée sur le véhicule. Le projet est distribué sous licence MIT et n'est ni affilié à BYD, ni approuvé, ni soutenu par BYD.

Voir également [CHANGELOG.md](CHANGELOG.md).
