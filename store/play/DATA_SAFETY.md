# Google Play Data Safety Form Answers

Form location: **Policy and programs → App content → Data safety**

Basis: Per [Data safety guidelines](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en), **"collect"** means transmitting data off a user's device, **"share"** means transferring data to a third party (off-device or to another app on-device), and **on-device-only processing** does not need to be disclosed as collection. Cache Cleaner (`io.github.sajad3731.cachecleaner`) has **no `INTERNET` permission**, **no third-party analytics/ad SDKs**, and sends nothing off the device or to any other app.

## Prerequisites
- **Privacy Policy URL**: `https://github.com/sajad3731/android-cache-cleaner/blob/main/PRIVACY.md` *(must be entered under App content → Privacy policy first).*

## Step-by-Step Questionnaire Answers

### 1. Overview
- **Does your app collect or share any of the required user data types?**
  - Answer: **No**

*(Because the answer is **No**, Google Play Console skips the Data types, Data usage & handling, Encryption in transit, and Account/Data deletion questions and displays the **"No data shared with third parties" / "No data collected"** badge on the store listing.)*

### 2. If Play Console Prompts Security / Deletion Follow-ups (Reference)
- **Is all of the user data collected by your app encrypted in transit?**
  - Not applicable (no data is transmitted off-device).
- **Do you provide a way for users to request that their data is deleted?**
  - Not applicable (no user data is collected off-device; local preferences and cleanup history can be cleared anytime via **Advanced → Clear history** or by uninstalling the app).

## Verification Notes for Audit
- Dependencies in `app/build.gradle.kts`: only `com.google.android.material:material:1.14.0` (plus transitive AndroidX UI libraries); no telemetry, crash-reporting, or ad SDKs.
- Local storage (`Prefs.kt`): stores excluded packages, min cache threshold, reminder schedule, theme preferences, and up to 30 cleanup history entries in private `SharedPreferences` (`MODE_PRIVATE`, `android:allowBackup="false"`). Never leaves the device.
- Accessibility / Usage access / Installed launcher apps: processed strictly in memory on-device; never transmitted or shared.
