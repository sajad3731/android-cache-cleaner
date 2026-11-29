# Accessibility Declaration Demo Video Script (Google Play)

Google Play's [Use of the AccessibilityService API](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en) requires a short video demonstrating all 5 items below in one clear flow.

## Technical Requirements
- **Length**: Keep between **45 and 75 seconds** (no official hard cap is stated in the policy article, but short ~1-minute videos speed up manual review).
- **Language**: Capture on an **English (`en-US`)** device locale so the reviewer can read all UI text directly; add simple English captions or voice-over explaining what happens on Android Settings screens.
- **Hosting**: Upload to YouTube as **Unlisted** (preferred by Play per [answer/9214102](https://support.google.com/googleplay/android-developer/answer/9214102?hl=en)) or share a direct MP4 link. Do **not** make it Private, and turn off ads/monetization.
- **Device**: Record the **`play` flavor** (`assemblePlayRelease` or `bundlePlayRelease`) on a physical Android phone or clean emulator (1080p portrait) with a few apps holding cache.

---

## Shot List (One Continuous Recording, ~60 s)

| Time | What to Do on Screen | Mandatory Play Requirement Covered |
| --- | --- | --- |
| **0:00 – 0:06** | Start on the phone home screen or app drawer. Tap the **Cache Cleaner** icon to launch the app. *(If Usage access is not yet granted, quickly show tapping "Allow usage access" → enabling it → returning so cached apps appear.)* | 1. Opening the app on the device. |
| **0:06 – 0:18** | On `MainActivity`, show the scanned apps list, then tap **Clean all** (`R.id.primaryButton`) so the **Prominent Disclosure** dialog (`Turn on one-tap cache cleaning`) opens. Pause ~5 seconds so the **entire disclosure text** and both buttons (`Agree and turn on`, `Not now`) are clearly legible. *(If the text scrolls on a small screen, scroll slowly from top to bottom.)* | 2. Flow to the prominent disclosure & consent screen with full text visible (`AccessibilityService_description` alone is insufficient). |
| **0:18 – 0:26** | Tap **Not now**. Show the dialog closes, Accessibility remains off, and the app remains usable (scroll the list or tap **Advanced** briefly). Then tap **Clean all** again to re-trigger the prominent disclosure dialog. | 3. Decline flow + re-triggering the prominent disclosure & consent screen. |
| **0:26 – 0:40** | On the disclosure dialog, tap **Agree and turn on**. Android opens Accessibility settings. Scroll to **Cache Cleaner** (under Downloaded apps), tap it, turn the toggle **On**, confirm Android's system dialog, and navigate back to Cache Cleaner. | 4. Consent flow + granting Accessibility permission in Android Settings. |
| **0:40 – 1:00** | Back in Cache Cleaner, tap **Clean all**. Show the full-screen cleaning overlay (`Cleaning cache…`, progress bar, app count/name, **Stop** button) working through several apps (you can briefly show tapping **Stop** or letting a small batch finish cleanly back to `MainActivity` displaying the *"Freed X from N apps"* report). | 5. Core feature using Accessibility capabilities (user-initiated, deterministic Settings Clear cache). |

## Checklist Before Uploading
- [ ] Recorded using the **`play` flavor** (no Junk files card visible).
- [ ] Entire `enable_message` text is sharp, uncropped, and readable for several seconds.
- [ ] Both **Not now** (decline + re-trigger) and **Agree and turn on** flows are shown.
- [ ] No sensitive personal messages, emails, or notifications appear in the status bar or app list.
- [ ] YouTube privacy is set to **Unlisted** (not Private).
