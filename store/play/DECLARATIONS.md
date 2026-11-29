# Google Play Permissions Declarations (`play` flavor)

## 1. AccessibilityService API Declaration (**Required** — `isAccessibilityTool="false"`)

Form location in Play Console: **Policy and programs → App content → Accessibility** (or triggered automatically when uploading `app-play-release.aab` containing `BIND_ACCESSIBILITY_SERVICE`).

### Question-by-Question Draft (Non-Accessibility Tool)

1. **Is your app an accessibility tool (`isAccessibilityTool="true"`)?**
   - Metadata declares `android:isAccessibilityTool="false"`. Play Console detects this automatically and opens the *non-accessibility tool* declaration.

2. **Why does your app need to use the Accessibility Services API? (Select all that apply)**
   - Select: **App functionality**
   - Leave unchecked: Analytics, Developer communications, Fraud prevention/security/compliance, Advertising or marketing, Personalization, Account management.

3. **Do you collect and/or share personal or sensitive data using the accessibility capabilities?**
   - Answer: **No**
   - *(Per [User Data](https://support.google.com/googleplay/android-developer/answer/10144311?hl=en) and [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en), "collect" means transmitting off-device and "share" means transferring to a third party. `CacheCleanerService` has no `INTERNET` permission, acts only on Android Settings screens during a user-initiated run, and stores no screen content.)*

4. **Link to short video showing the prominent disclosure & consent flow:**
   - Enter your Unlisted YouTube link recorded per [DEMO_VIDEO_SCRIPT.md](DEMO_VIDEO_SCRIPT.md): `https://youtu.be/YOUR_VIDEO_ID`

5. **Reviewer Explanation / App Functionality Notes (if a text box is shown):**
   > Cache Cleaner helps users free storage by clearing other apps' cached data without root or ADB. Because Android offers no public API for an unprivileged app to clear another app's cache directly, `CacheCleanerService` (`isAccessibilityTool="false"`) performs rule-based, user-initiated UI automation strictly during a run started by the user:
   > 1. Before opening Accessibility settings (from either the main screen or Advanced), the app shows a standalone prominent disclosure explaining what is read on Settings screens, that nothing is collected or shared, and offers an explicit "Agree and turn on" button alongside a "Not now" decline path.
   > 2. When the user taps "Clean all" (or "Clear"), the service opens each chosen app's Storage page in Android Settings, locates the "Clear cache" button by known resource ID or Settings' localized label (explicitly ignoring any "Clear data" / "Clear storage" button or dialog), taps it, and returns to the app behind a full-screen overlay with a Stop button.
   > 3. The app declares no `INTERNET` permission and collects or transmits zero user data.

---

## 2. Permissions Dropped from the `play` Flavor (No Declaration Required)

The `play` flavor removes these permissions via `app/src/play/AndroidManifest.xml` (`tools:node="remove"`), so Play Console will **not** ask for their declaration forms:

- **`MANAGE_EXTERNAL_STORAGE` (All files access)** and **`WRITE_EXTERNAL_STORAGE`**: Removed along with `JunkActivity` in `play`.
  - *If ever kept in the future (not recommended — High rejection risk)*: Would need to qualify under *File management* (currently Junk files is secondary to cache cleaning), justify why `Storage Access Framework` / `MediaStore` cannot scan leftover package folders, `.thumbnails`, and empty directories across shared storage, and include a demo video.
- **`QUERY_ALL_PACKAGES`**: Replaced in `play` with a `<queries>` element for `MAIN`/`LAUNCHER` apps, `APPLICATION_DETAILS_SETTINGS`, `com.android.settings`, and `com.miui.securitycenter`.
  - *If ever kept in the future (not recommended — High rejection risk)*: Cache cleaners are not listed among permitted uses (`device search, antivirus apps, file managers, browsers`) in Play Console Help. If attempted anyway, justification would explain enumerating non-launcher/system apps for cache scanning and matching uninstalled package folders, with a video showing the list scan.

---

## 3. Other Permissions in `play` (No Declaration Form)

- **`PACKAGE_USAGE_STATS`**: Used strictly on-device with `StorageStatsManager` to read cache sizes (`UsageStatsManager` history is never queried). Explained in-app before opening Special app access settings (`need_usage_access`).
- **`POST_NOTIFICATIONS`**: Requested on Android 13+ only after user enables the optional reminder and confirms the pre-permission dialog.
- **`RECEIVE_BOOT_COMPLETED`**: Keeps the `JobScheduler` reminder scheduled after reboot.
