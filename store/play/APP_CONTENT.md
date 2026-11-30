# Google Play App Content Declarations (`play` flavor)

All items below live under **Policy and programs → App content** in Google Play Console.

---

## 1. Privacy Policy
- **URL**: `https://github.com/sajad3731/android-cache-cleaner/blob/main/PRIVACY.md`

---

## 2. App Access
- **Does your app restrict access to any parts (login, paid subscription, special credentials)?**
  - Select: **All functionality in my app is available without any access restrictions**
- **Note (if asked / for reviewers)**:
  > No account or sign-in exists. On first launch a disclosure dialog appears; tap "Agree" to continue ("Decline" closes the app). To test cache scanning, grant Usage access when prompted on the main screen. To test one-tap Clean all, tap Clean all, read the prominent disclosure, tap "Agree and turn on", and enable Cache Cleaner in Android Accessibility settings.

---

## 3. Ads
- **Does your app contain ads?**
  - Select: **No, my app does not contain ads**

---

## 4. Content Rating (IARC Questionnaire)
- **Contact email**: Your developer support email
- **Category**: **Utility, Productivity, Communication, or Other**
- **Questionnaire Answers**:
  - Violence / Fear / Sexuality / Nudity / Crude Humor / Profanity: **No** (all items)
  - Controlled Substances (Alcohol, Tobacco, Drugs): **No**
  - Gambling / Simulated Gambling: **No**
  - User-generated content / Social interaction / Chat / Sharing user content: **No**
  - Shares user's physical location with other users: **No**
  - Allows purchasing digital goods: **No**
  - Web browser / Search engine / Aggregator accessing unmoderated web content: **No**
  - **Expected Result**: **Everyone** (ESRB), **PEGI 3**, **USK 0**, **3+** (IARC Generic).

---

## 5. Target Audience and Content
Per [Manage target audience and app content settings](https://support.google.com/googleplay/android-developer/answer/9867159?hl=en), selecting any age group under 13 triggers the strict Families Policy review. Cache Cleaner is a device-administration/system-settings utility, not designed for children.
- **Target age groups**: Select **18 and over** *(or **13–15**, **16–17**, **18 and over**; recommended: **18 and over** to avoid unintended child-directed rules, as Google specifically advises not picking mixed child+adult groups unless the app is explicitly designed for children).*
- **Store presence — Could your store listing unintentionally appeal to children?**
  - Answer: **No** *(no cartoon characters, games, or child-oriented graphics; clean utility UI and plain trash-bin/sparkle icon).*

---

## 6. News / COVID-19 / Financial / Government / Health Apps
- **Is your app a news app?** → **No**
- **Government apps?** → **No**
- **Financial features?** → **No**
- **Health apps?** → **No**

---

## 7. Store Settings (Grow users → Store presence → Store settings)
- **App or game**: **App**
- **Category**: **Tools**
- **Tags**: Manage in Play Console (`Tools` / `Utilities` / `Storage` if offered in tag picker — max 5).
- **Pricing**: **Free** (cannot be changed to Paid after publishing).
- **Store listing contact email**: Required (public support email; website optional: `https://github.com/sajad3731/android-cache-cleaner`).
