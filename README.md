# Cache Cleaner

A free, open-source Android app that finds the cache of every installed app and clears it.

[![Build](https://github.com/sajad3731/android-cache-cleaner/actions/workflows/build.yml/badge.svg)](https://github.com/sajad3731/android-cache-cleaner/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

## Install

Download the latest APK from [Releases](https://github.com/sajad3731/android-cache-cleaner/releases/latest) and open it on your phone (Android 8.0 or newer). On Android 13+, first allow **Restricted settings** for the app (see below).

## What it does

- Scans all installed apps and shows how much cache each one holds, largest first, with the total.
- **Clean all** clears the cache of every app that holds any; each row also has its own **Clear** button.
- **Junk files**: leftover folders of removed apps, app installers (`.apk`), thumbnail caches, empty folders and old large downloads on shared storage, grouped with sizes. You pick what to delete.
- **Advanced** screen: one-tap cleaning status, appearance, a size limit (0 to 50 MB in 1 MB steps, 1 MB by default; smaller caches are also left out of the main list) and apps for Clean all to skip (long-press a row on the main screen too), a daily or weekly cleaning reminder, and a history of freed space.
- English and Persian interface (right-to-left in Persian). Follows the phone language by default; choose System, English or فارسی in Advanced.

Only cache is cleared. Data apps keep elsewhere (downloads, offline media, logins) is never touched. Everything works on a normal phone: no root, no adb, no Developer options.

## How cleaning works

Android lets no normal app clear another app's cache. The public `StorageManager.allocateBytes` route only frees cache above a reserve of up to 5 GiB, and `ACTION_CLEAR_APP_CACHE` only reaches caches on shared storage, so neither clears what users expect.

Cache Cleaner therefore uses an Accessibility service that does what the user would do: it opens each app's Storage page in Settings and presses Clear cache. Where Settings offers it (Samsung, AOSP 11+), each app's Storage page opens directly through `com.android.settings.APP_STORAGE_SETTINGS`, skipping App info. Each step reacts to Settings' window events instead of waiting fixed delays. Once Clear cache is pressed, Android finishes the job in the background, so the service waits only a moment for a "Clear cache?" dialog and moves on; once an app in the run cleared without one, later apps move on right after the press. On a Galaxy S24 Ultra a run took about 0.7 s per app (28 apps in 20 s) before this last shortcut. An app that fails is retried once at the end; apps still skipped are named in the report. A full-screen overlay covers Settings while it works, shows progress, has a Stop button, and keeps the screen on. Settings cannot be worked behind the lock screen, so if the phone is locked mid-run, the run pauses and goes on after the unlock (within 10 minutes; later, it ends as stopped). Until the service is turned on, each row's Clear button can open that app's Settings page instead.

The button is found by an id that only Clear cache uses (`cache_button` on Samsung) or by Settings' own localized label, never by position, and a button or dialog with Clear data / Clear storage text in it is never pressed. Labels are read from the package that shows App info (`storage_label`, `storage_settings_for_app`, `clear_cache_btn_text` and OEM variants), with English and Persian fallbacks:

- **Samsung (One UI)**: tested on a Galaxy S24 Ultra.
- **Pixel / AOSP, Oppo / OnePlus (ColorOS), Vivo**: Storage (or Storage & cache / Storage usage) row, then the Clear cache button; a "Clear cache?" confirmation is accepted only when it mentions cache and not data. Not tested on a device yet.
- **Xiaomi (MIUI, HyperOS)**: App info lives in the Security app (`com.miui.securitycenter`) and has no Storage page. Its bottom Clear data button only opens a menu; in it, only Clear cache is pressed. Not tested on a device yet.

### Junk files

With **All files access** (`MANAGE_EXTERNAL_STORAGE`; the storage permission on Android 8 to 10), the scanner walks shared storage and groups:

- leftovers of removed apps: `Android/media/<package>` and top-level folders named like a package (`com.example.app`) that no installed app's package equals, starts with or extends (not selected by default);
- `.apk`, `.apks`, `.xapk`, `.apkm` files (only an `.apk` of an app installed at the same or a newer version is selected by default);
- `.thumbnails` folders (contents only; Android rebuilds them);
- empty folders (standard folders such as `DCIM` or `Download` stay; a folder that gained a file since the scan is kept);
- files in `Download` of at least 50 MB unchanged for 90 days (not selected by default).

`Android/data` and `Android/obb` are never read or touched. Each group can be expanded to check its items before deleting.

### Cleaning reminder

A periodic `JobScheduler` job (daily or weekly, first run after one period) measures the cache Clean all would free and, from 50 MB, posts a notification. Tapping it opens the app and starts Clean all. The job never cleans by itself: the Accessibility engine works through Settings on screen, which must never happen without the user. Android 13+ asks for the notification permission when the reminder is turned on.

## Permissions

- **Usage access**: Android needs it to report other apps' cache sizes.
- **Accessibility service**: presses Clear cache in Settings, only during a cleaning the user started.
- **All files access** (`MANAGE_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE` up to Android 10): Junk files only.
- `QUERY_ALL_PACKAGES`: so the scan covers every installed app, system apps included.
- `POST_NOTIFICATIONS`: the cleaning reminder.
- `RECEIVE_BOOT_COMPLETED`: keeps the reminder after a restart.

## Android and app stores

The app targets Android 16 (API 36) and supports Android 8.0 (API 26) and newer. It is aimed at Cafe Bazaar and Myket first. Google Play restricts `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE` and Accessibility services that are not accessibility tools, so a Play release needs declarations that Google may reject.

On Android 13 and newer, a sideloaded APK must first get **Allow restricted settings** (App info, ⋮) before its Accessibility service can be turned on.

When you install the APK by hand, Google Play Protect may warn about or block it, because the app uses an Accessibility service together with Usage access, the installed apps list and All files access. All of them are used only for cleaning, as described in the [privacy policy](PRIVACY.md); the app has no `INTERNET` permission and sends nothing anywhere. If Play Protect blocks the install, install from Cafe Bazaar or Myket instead, or allow it in Play Protect settings.

## Privacy policy

On first launch the app shows a disclosure dialog (installed-apps access, Usage access, later prompts) and reads nothing until you tap **Agree**; **Decline** closes the app. The policy is readable inside the app from the main toolbar menu and from Advanced.

The [privacy policy](PRIVACY.md) is also available at [https://github.com/sajad3731/android-cache-cleaner/blob/main/PRIVACY.md](https://github.com/sajad3731/android-cache-cleaner/blob/main/PRIVACY.md). Enter this public URL in the Play Console and complete the Data safety section based on the exact version submitted.

## Build and run

Open the project in a current Android Studio with the Android 16 (API 36) SDK installed, then run the `app` configuration on a device or emulator. You can also build a debug APK with:

```sh
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Release build

Release signing reads `keystore.properties` at the project root. It and any `*.jks` / `*.keystore` file are git-ignored. Without it, release builds are unsigned and Cafe Bazaar rejects them with "The package must not be signed with a debug key."

Use one release key for both stores, and keep the keystore outside the repo. A lost key cannot be recovered, and the app can then never be updated.

Create the keystore once:

```sh
mkdir -p ~/Documents/android-keys/cachecleaner
keytool -genkeypair -v \
  -keystore ~/Documents/android-keys/cachecleaner/cachecleaner-release.jks \
  -alias release -keyalg RSA -keysize 2048 -validity 10000
```

Then create `keystore.properties` in the project root (`storeFile` may be absolute, or relative to the project root):

```properties
storeFile=/Users/you/Documents/android-keys/cachecleaner/cachecleaner-release.jks
storePassword=...
keyAlias=release
keyPassword=...
```

Build the signed Cafe Bazaar APK:

```sh
./gradlew assembleBazaarRelease
```

The APK is written to `app/build/outputs/apk/bazaar/release/app-bazaar-release.apk`. Check the signature with `apksigner verify --print-certs <apk>` from the Android SDK build-tools.

Build the Play bundle:

```sh
./gradlew bundlePlayRelease
```

The bundle is written to `app/build/outputs/bundle/playRelease/app-play-release.aab`.

Raise `versionCode` in `app/build.gradle.kts` before every upload.

### Back up

Keep these in at least two offline or encrypted places:

- the `.jks` keystore
- `keystore.properties` (store password, alias, key password)
- for each release, the APK or AAB and `app/build/outputs/mapping/<flavor>Release/mapping.txt`

On a new machine, copy the keystore and `keystore.properties` back and fix `storeFile`.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Bug reports with the phone model and Android version help most.

## License

[MIT](LICENSE) © 2026 Sajad Mahdian
