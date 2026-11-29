# Google Play Graphics & Screenshot Requirements

Specifications verified against [Add preview assets to showcase your app](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en).

## 1. Asset Specifications

| Asset | Required | Format | Dimensions & Ratio | Max Size | Status / Notes |
| --- | --- | --- | --- | --- | --- |
| **App Icon** | Yes | 32-bit PNG (with alpha) | `512 × 512` px (`1:1`) | `1024 KB` | **Ready** at `play-store/icon-512.png` (`512×512`, PNG with alpha, ~218 KB). |
| **Feature Graphic** | Yes | JPEG or 24-bit PNG (**no alpha**) | `1024 × 500` px | — | **Must be created** (see brief below). Displayed on Play collections and as preview-video cover. |
| **Phone Screenshots** | Yes (`2` min, `4+` recommended, `8` max) | JPEG or 24-bit PNG (**no alpha**) | Sides `320–3840` px; longest side `≤ 2.3 ×` shortest side (`9:16` `1080×1920` or `16:9` `1920×1080` recommended for promotion) | `8 MB` each | Capture on real device using **`play` flavor** (no Junk files card). |
| **Preview Video** | Optional | YouTube URL | Public or Unlisted, ads disabled, no timecode params | — | Optional for Tools apps; do not confuse with the Accessibility declaration demo video. |

---

## 2. Feature Graphic Brief (`1024 × 500`, No Alpha)

Per [answer/9866151](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en):
- **Palette**: Use the app's teal gradient (`#25947D` → `#0D4A3F`) with soft mint (`#A4F2DC`) and warm gold (`#FFD45C`) highlights from `play-store/icon.svg`. Avoid pure white, pure black, or dark gray backgrounds so it does not blend into Play Store themes.
- **Avoid Cutoff Zones & Clutter**: Keep all focal elements (title text or stylized UI card / bin-and-sparkle motif) inside the central ~70% safe area (`~150 px` horizontal margin, `~75 px` vertical margin), as Play crops edges on some placements.
- **What to Include**:
  - Left/center: Clean abstract Material 3 summary pill/card graphic (e.g., `"248 MB"` / `"Cache cleared"` or minimal teal/mint waveform + sparkle motif, avoiding realistic phone hardware frames that Play guidelines advise against).
  - Right/center: Short crisp wordmark **`Cache Cleaner`** without repeating the full app icon verbatim or copying promotional badges.
- **Strictly Forbidden**: No `"Free"`, `"Best"`, `"#1"`, `"Top"`, `"No. 1"`, Google Play badges, star ratings, or device mockup silhouettes.
- **Export**: `1024 × 500` px, JPEG (high quality) or 24-bit PNG with **alpha channel removed** (`sips` / Photoshop / Figma export without transparency).

---

## 3. Phone Screenshot Capture Plan (`play` flavor)

Capture **`en-US`** screenshots (for default listing) and **`fa-IR`** screenshots (for Persian listing) using the **`play` flavor** (so Junk files is not shown):

1. **Main screen — Cache scan (`Light`)**: Hero card showing total cache found (`Clean all`) and top apps sorted by size.
2. **One-tap cleaning overlay (`Dark` or `Pure black`)**: `overlay_cleaning` mid-run showing wavy progress indicators and **Stop** button.
3. **Post-clean report (`Light`)**: `MainActivity` after run finishes showing freed space summary (`Freed X from N apps`).
4. **Advanced settings (`Pure black`)**: Theme selector, Pure black OLED switch, Minimum cache slider, Cleaning reminder, and local History.
5. *(Optional 5th shot)* **In-app Accessibility disclosure (`Light`)**: Showing transparency (`Turn on one-tap cache cleaning` dialog).

**Important**: Modern phones often shoot `9:20` (`2.22×`), which is inside Play's `≤ 2.3×` limit (`320–3840 px`), though `1080×1920` (`9:16`) is required if you want eligibility for Google Play's large-format editorial/recommendation slots.
