# Cafe Bazaar Graphics & Screenshot Plan

All specifications below match Cafe Bazaar's current Developer Portal guidelines (`developers.cafebazaar.ir`: [app-release](https://developers.cafebazaar.ir/fa/document/developers-panel/app-release/), [overview](https://developers.cafebazaar.ir/fa/document/developers-panel/overview/), [icon-design](https://developers.cafebazaar.ir/fa/document/build-app/icon-design/)).

## 1. Required & Optional Visual Assets

| Asset | Required | Format | Dimensions & Ratio | Max Size | Notes |
| --- | --- | --- | --- | --- | --- |
| **App icon** | Yes | PNG | `1:1`, min `512×512` px, max `3000×3000` px | 3 MB | Square, **no** rounded corners, **no** outer drop shadow (Bazaar applies both automatically). Must match the installed launcher icon. Ready at `play-store/icon-512.png`. |
| **Screenshots** | Yes (min 1; 5–6 recommended; max 12) | PNG or JPG | Any phone resolution (portrait `9:16` / `9:20` natural phone capture recommended) | 1 MB each | Must show actual in-app UI; do not use iPhone device frames or promotional hype ("تخفیف", "رایگان", fake badges). |
| **Header cover** (`تصویر سر صفحه`) | Optional (recommended) | PNG | `5:2` aspect ratio, min `720×288` px (e.g. `1500×600` px) | 1 MB | Displayed at the top of the app detail page in Bazaar. |
| **Promotion screenshots** (`اسکرین‌شات‌های پروموشن`) | Optional | JPG | `16:9` aspect ratio, min `1152×648` px (e.g. `1920×1080` px) | 1 MB | Used in Bazaar's Explore / Featured horizontal cards. |
| **Videoshot** | Optional | Aparat link | Under 10 minutes | — | Separate Persian and English Aparat URLs supported. |

## 2. Screenshot Plan (Capture on Real Device)

Capture screenshots on a clean Android phone (not an emulator with placeholder artifacts). Set a clean status bar (good battery/signal, no personal notification icons) and ensure visible app lists contain common, non-sensitive apps with meaningful cache sizes (e.g. browser, maps, messaging, media apps).

### Primary Set — Persian (`fa-IR`, RTL)
1. **Main screen — Cache scan results (`Light`)**
   - **Screen / State**: `MainActivity` after Usage access is granted and scan finishes, with several apps holding cache (e.g. 200+ MB total) and one row showing `skipped` optional or clean list.
   - **Purpose**: Immediately communicates total cache found, the `پاک کردن همه` CTA, the `فایل‌های اضافی` card, and per-app cache breakdown.
2. **Cleaning in progress overlay (`Dark` or `Pure black`)**
   - **Screen / State**: `CacheCleanerService` active overlay (`overlay_cleaning`) mid-run showing circular + linear wavy progress indicators, `"۴ از ۲۴ · نام برنامه"`, and the `توقف` button.
   - **Purpose**: Shows both dark/OLED polish and safe, transparent user-controlled cleaning with Stop.
3. **Post-clean report on Main screen (`Light`)**
   - **Screen / State**: `MainActivity` right after a cleaning run finishes (`report_freed` banner visible inside the hero card, e.g. `"۲۴۰ مگابایت از ۱۸ برنامه آزاد شد."`).
   - **Purpose**: Proves measurable results without misleading claims.
4. **Junk files screen (`Light`)**
   - **Screen / State**: `JunkActivity` after scanning shared storage, with 2–3 groups visible (e.g., `فایل‌های نصبی`, `حافظه پنهان تصاویر کوچک`, `پوشه‌های خالی`) and **one group expanded** showing individual items and checkboxes.
   - **Purpose**: Demonstrates granular control where the user chooses exactly what to delete.
5. **Advanced screen — Controls & History (`Pure black` / `Dark`)**
   - **Screen / State**: `AdvancedActivity` scrolled slightly or showing the Theme / Pure black toggle, Min cache size slider (`حداقل حجم`), Cleaning reminder (`یادآور پاک‌سازی`), and `تاریخچه` with a few freed-space entries.
   - **Purpose**: Highlights customization, OLED pure-black mode, and local cleanup history.
6. **Optional 6th shot — In-app Accessibility Disclosure (`Light`)**
   - **Screen / State**: `MainActivity` with the `روشن کردن پاک‌سازی با یک لمس` disclosure dialog open (`enable_title` / `enable_message`).
   - **Purpose**: Builds user trust by showing transparency before requesting Accessibility access (also helpful during Bazaar review).

### Secondary Set — English (`en-US`, LTR)
Capture the same core 4–5 screens (`MainActivity` scan result in Light, `overlay_cleaning` in Dark, `JunkActivity` expanded in Light, `AdvancedActivity` in Pure black) under English system locale (`en-US`) if populating Bazaar's English media tab or preparing unified assets before Play.

## 3. Header Cover (`5:2` PNG) & Promotion Graphic (`16:9` JPG) Brief
- **Palette**: Use the app's teal gradient (`#25947D` → `#0D4A3F` from `play-store/icon.svg`) with crisp white/mint Material 3 Expressive accents (`#A4F2DC`, `#FFD45C`).
- **Composition (`5:2`, e.g. `1500×600` PNG)**: Clean teal gradient background with the white bin+sparkles icon on one side and an Android phone frame (strictly Android—never an iPhone silhouette, per Bazaar banner guidelines) showing `MainActivity` on the other; leave generous margin and keep text minimal or absent so it stays readable at small widths.
- **Composition (`16:9`, e.g. `1920×1080` JPG)**: Same visual language featuring two angled Android screens (`MainActivity` in Light + `JunkActivity` or `AdvancedActivity` in Pure black) on the `#25947D` → `#0D4A3F` backdrop.
