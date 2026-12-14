<div align="center">

<img src="docs/assets/aether-icon.png" alt="AETHER Launcher Icon" width="104" height="104" />

# AETHER Launcher

**Your Space. Your Style. Your Control.**

A fast, deeply customizable native Android home launcher built with Kotlin, Jetpack Compose, and Material 3—featuring glassmorphism, real Android widgets, gesture controls, Keystore-protected hidden apps, and JSON backup &amp; restore.

[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%E2%80%9336)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/exexevil/AETHER-Launcher/releases)
[![Version](https://img.shields.io/badge/Version-1.0.0-7C3AED?style=for-the-badge)](https://github.com/exexevil/AETHER-Launcher/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-38BDF8?style=for-the-badge&logo=kotlin&logoColor=white)](app/build.gradle.kts)
[![CI](https://img.shields.io/github/actions/workflow/status/exexevil/AETHER-Launcher/android-build.yml?branch=main&style=for-the-badge&label=Android%20CI)](https://github.com/exexevil/AETHER-Launcher/actions/workflows/android-build.yml)

[Download APK](https://github.com/exexevil/AETHER-Launcher/releases) •
[Screenshots](#-screenshots) •
[Features](#-features-and-capabilities) •
[Customization](#-personalization-and-themes) •
[Backup & Restore](#-backup-and-restore) •
[Permissions](#-permissions-and-privacy) •
[Build from Source](#-building-from-source)

</div>

---

## 📖 Overview

**AETHER Launcher** (`com.aether.launcher`) replaces the default Android home screen with a fluid, privacy-first workspace crafted in native Jetpack Compose. Instead of relying on trackers or bloated background services, it stores layouts locally in **Room** and preferences in **Jetpack DataStore**, delivers instant visual feedback via a **live customization preview**, and puts every detail—from app drawer vertical spacing to floating long-press menus—under your control.

### Quick Highlights

- **100% Native Jetpack Compose & Material 3** UI with spring transitions and low-power fallback options
- **10 Built-in Launcher Themes** & **10 Clock/Weather Widget Themes** with live preview before applying
- **Real Android `AppWidgetHost`** support for binding, placing, and resizing third-party widgets
- **16 Customizable Gestures** across Home & App Drawer, including optional **Double Tap to Sleep**
- **Keystore-Backed Hidden Apps Vault** secured with salted PBKDF2 PIN + Android Biometric authentication
- **Zero-Permission SAF JSON Backup & Restore** to internal storage, Google Files, Google Drive, or any provider

---

## 📱 Screenshots

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/assets/aether-home-screen.png" alt="AETHER Launcher Home Screen" width="260" />
      <br />
      <strong>Clean Home Screen</strong>
      <br />
      <sub>Minimal date &amp; time display, clean icon dock, and Aurora Glass wallpaper blur.</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/assets/aether-app-drawer.png" alt="AETHER Launcher App Drawer" width="260" />
      <br />
      <strong>Glassmorphic App Drawer</strong>
      <br />
      <sub>Top search bar, 4-column adaptive grid, smooth side scrollbar, and frosted backdrop.</sub>
    </td>
  </tr>
</table>

<details>
<summary><strong>View Built-in Wallpaper Assets Included in the App</strong></summary>
<br />
<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/assets/aether-wallpaper-aurora.jpg" alt="Aurora Glass Built-in Wallpaper" width="220" />
      <br />
      <sub><strong>Aurora Glass</strong> (<code>BuiltInWallpaper.AURORA_GLASS</code>)</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/assets/aether-wallpaper-nebula.jpg" alt="Nebula Ribbon Built-in Wallpaper" width="220" />
      <br />
      <sub><strong>Nebula Ribbon</strong> (<code>BuiltInWallpaper.NEBULA_MINIMAL</code>)</sub>
    </td>
  </tr>
</table>
</details>

---

## ✨ Features and Capabilities

### 🏠 Home Screen & Dock
- **Multi-Page App Grid:** Arrange apps across home pages with configurable **3–6 columns** and **4–7 rows**.
- **Customizable Dock:** Toggle the bottom dock, set **2–6 pinned icon slots**, and switch between frosted glass and transparent dock modes.
- **Page Indicators & Wallpaper Controls:** Pick `Pill`, `Dots`, `Line`, or `Hidden` page indicators; choose built-in wallpapers, system wallpaper, or custom photos with pan/crop, dim, and blur controls.

### 🗂️ App Drawer & Vertical Spacing
- **8 App List Background Styles:** `Frosted Glass`, `Dark Glass`, `Light Glass`, `Solid Color`, `Gradient`, `AMOLED Black`, `Transparent`, and `Custom Wallpaper`.
- **Advanced Layout & Vertical Spacing:** Independently adjust **vertical spacing (`2–36 dp`)**, **horizontal spacing (`2–24 dp`)**, **grid columns (`3–6`)**, **app item height (Auto or `72–140 dp`)**, **tile padding (`0–16 dp`)**, icon size (`36–76 dp`), and label size (`10–18 sp`).
- **Sorting & Categories:** Sort apps `A – Z`, `Recent`, `Frequent`, or `Custom`, with optional category filter chips and a dynamic fast-scroll thumb.
- **Integrated App Search:** Position the search pill at `Top`, `Bottom`, or `Floating Pill`, customize height/width/opacity/blur/corner radius, and manage recent search history.

### 🎛️ App Icons, Labels & Floating Context Menu
- **Anchored Floating Glass Menu:** Long-press any app on Home, Dock, or App Drawer to open an edge-aware floating glass panel with quick actions.
- **Per-App Editing:** Rename any app label, apply a custom cropped/scaled image icon from Android Photo Picker, toggle Favorites (Dock), add to Home, inspect App Info, Share, or Uninstall with confirmation.
- **5 Global Icon Shapes:** Switch globally between `Circle`, `Squircle`, `Rounded Square`, `Teardrop`, and `Soft Tile`.

### 👆 Gesture Controls & Screen Lock
- **10 Home Gestures & 6 Drawer Gestures:** Configure single tap, double tap, long press, 1-finger swipes (up/down/left/right), and 2-finger swipes/tap to trigger actions such as opening App Drawer, Search, Quick Settings, Notifications, Recents, Widgets, Settings, or launching any chosen app.
- **Double Tap to Sleep:** Lock the screen cleanly by double-tapping an empty home screen area using the optional `AetherLockAccessibilityService` (with a black dim-screen fallback if Accessibility is not enabled).

### 🕒 Widgets, Clock & Weather
- **Real Android Widgets:** Pin and resize third-party Android home screen widgets via `AppWidgetHost`.
- **10 Built-in Clock & Weather Widget Themes:** Includes `Minimal Digital Clock`, `Premium Glass Clock`, `Neon Digital Clock`, `Editorial Typography Clock`, `Minimal Date & Time`, `Modern Weather & Clock`, `Frosted Glass Weather`, `AMOLED Clock`, `Gradient Clock`, and `Minimal Dashboard Widget`.
- **Clock Typography & Layout:** Customize 12h/24h format, seconds counter, 5 font families (`Space Grotesk`, `Plus Jakarta`, `JetBrains Mono`, `Editorial Serif`, `Clean Sans`), font weights, alignments, and background glass styling.
- **Live Netrokona Weather (°C):** Built-in Open-Meteo integration displaying live temperature, daily high/low, humidity, wind, and multi-day forecast in Celsius for **Netrokona, Bangladesh** (`24.8709, 90.7279`) with local DataStore caching and zero GPS usage.

### 🔐 Hidden Apps Vault & Performance
- **Keystore-Protected Hidden Vault:** Hide selected apps from Home and App Drawer behind an Android Keystore AES-GCM encrypted, PBKDF2-salted PIN with recovery question support and optional **BiometricPrompt** (fingerprint/face) unlock.
- **Performance Pipeline:** Pre-caches `ImageBitmap` icons and performs background-thread filtering (`Dispatchers.Default`) and downsampled wallpaper decoding (`Dispatchers.IO`), with toggles for **Reduced Motion** and **Lightweight Glass Fallback**.

---

## 🎨 Personalization and Themes

Every visual category in **Settings** features a **sticky live preview** at the top of the screen with instant **Apply**, **Cancel**, and **Reset** controls.

| Customization Category | Available Options |
| :--- | :--- |
| **Themes (10 Built-in)** | `Obsidian Glass`, `Aurora Neon`, `Minimal White`, `Midnight AMOLED`, `Arctic Frost`, `Sunset Gradient`, `Cyberpunk`, `Material You`, `Lavender Dream`, `Crystal Clear` |
| **Theme Mode & Accents** | `Dark`, `Light`, `System` + 6 accent presets (`Aether Cyan`, `Nebula Violet`, `Emerald Pulse`, `Solar Amber`, `Rose Quartz`, `System Dynamic`) + custom hex color palette |
| **Glass Effects** | Glass toggle, transparency alpha, blur radius (`0–30 dp`), tint color, border opacity, highlight & shadow intensity, corner radius, `Dark/Light/Auto` glass variant, and low-power fallback |
| **App List Layout** | Vertical spacing (`2–36 dp`), horizontal spacing (`2–24 dp`), columns (`3–6`), icon size (`36–76 dp`), font size (`10–18 sp`), item height, and padding |

---

## 💾 Backup and Restore

AETHER Launcher includes built-in **Backup & Restore** under **Settings → Backup & Restore** powered by Android's native **Storage Access Framework (SAF)**.

- **Export Settings Backup:** Writes all launcher preferences (themes, home grid, dock, app drawer layout & vertical spacing, search bar, clock, weather preferences, glass effects, and gestures) into a readable, structured `.json` file (`aether-launcher-settings-YYYY-MM-DD.json`).
- **Choose Any Storage Provider:** Save and select backup files across internal storage, Google Files, Google Drive, or any installed document provider—without requesting broad storage permissions.
- **Safe Confirmation Flow:** Selecting a backup validates the JSON schema first and presents a confirmation dialog showing the filename and export timestamp before replacing current settings.

<details>
<summary><strong>Example Backup JSON Structure</strong></summary>

```json
{
  "format": "aether_launcher_settings_backup",
  "schemaVersion": 1,
  "appId": "com.aether.launcher",
  "appVersion": "1.0.0",
  "exportedAtIso": "2026-12-14T10:00:00Z",
  "exportedAtEpochMs": 1797242400000,
  "settings": {
    "selectedTheme": "OBSIDIAN_GLASS",
    "gridColumns": 4,
    "gridRows": 5,
    "drawerColumns": 4,
    "drawerVerticalSpacingDp": 14,
    "drawerHorizontalSpacingDp": 8,
    "widgetThemeStyle": "PREMIUM_GLASS_CLOCK",
    "homeDoubleTapAction": "LOCK_SCREEN"
  }
}
```

</details>

> **Note:** Backups are user-initiated via Android's system file picker; AETHER does not run automatic background cloud synchronization.

---

## 🚀 Installation & Getting Started

### 1. Download & Install APK

1. Open the [**GitHub Releases**](https://github.com/exexevil/AETHER-Launcher/releases) page and download the latest `AETHER-Launcher-*.apk` release asset.
2. Open the downloaded `.apk` on your Android device (**Android 8.0 Oreo / API 26 or higher**).
3. If prompted by Android, allow installing apps from your browser or file manager.

### 2. Initial Setup

1. Launch **AETHER Launcher** to walk through the quick onboarding guide.
2. Tap **Set as Default Launcher** (or go to **Android Settings → Apps → Default apps → Home app** and choose **AETHER Launcher**).
3. *(Optional)* To use **Double Tap to Sleep** or **Open Recent Apps** gestures, enable **AETHER Screen Lock** under **Android Settings → Accessibility** via **Settings → Advanced Settings → Accessibility Service Setup**.

---

## 🔒 Permissions and Privacy

AETHER Launcher follows strict least-privilege principles and includes zero advertising SDKs or analytics trackers.

| Permission / Capability | Purpose | Optional? |
| :--- | :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Fetches Open-Meteo weather forecasts for Netrokona, Bangladesh | Normal install permission |
| `VIBRATE` | Subtle haptic feedback on gestures and long-press actions | Normal install permission |
| `REQUEST_DELETE_PACKAGES` | Triggers Android's standard uninstall confirmation when selected from an app's menu | Prompted only on uninstall |
| Accessibility Service (`AetherLockAccessibilityService`) | Performs lock-screen and recents actions for gestures (`canRetrieveWindowContent="false"`, `canPerformGestures="false"`) | **Optional** |
| Media & Backup Files | Uses Android's zero-permission **Photo Picker** and **Storage Access Framework**—no `READ_EXTERNAL_STORAGE` or `MANAGE_EXTERNAL_STORAGE` | Zero broad permissions |
| Location / GPS | Not requested; weather is fixed to Netrokona (`°C`) | Not used |

---

## 🛠️ Building from Source

### Prerequisites

- **JDK 21** (Temurin / OpenJDK)
- **Android SDK** with `platform-tools`, `platforms;android-36`, `platforms;android-36.1`, and `build-tools;36.0.0`

### Build & Test Commands

```bash
# Clone the repository
git clone https://github.com/exexevil/AETHER-Launcher.git
cd AETHER-Launcher

# Run all unit and Robolectric Compose UI tests
./gradlew :app:testDebugUnitTest

# Build the debug APK
./gradlew :app:assembleDebug
```

The generated APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

### Repository Structure

```text
AETHER-Launcher/
├── app/
│   ├── build.gradle.kts              # App module config (com.aether.launcher, minSdk 26, targetSdk 36)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml   # Launcher HOME intent, Accessibility service, minimal permissions
│       │   ├── java/com/example/
│       │   │   ├── apps/             # AppRepository (installed apps, icon bitmap pre-cache)
│       │   │   ├── core/             # Domain models, preferences schema, system launcher utils
│       │   │   ├── data/             # Room DB (home/dock/icons), DataStore prefs, SAF JSON backup
│       │   │   ├── security/         # Keystore AES-GCM + PBKDF2 PIN & Biometric vault manager
│       │   │   ├── services/         # Optional AetherLockAccessibilityService
│       │   │   ├── ui/               # Compose UI (Home, Drawer, Context Menu, Settings, Onboarding, Vault)
│       │   │   ├── weather/          # Open-Meteo Retrofit/Moshi repository (Netrokona °C)
│       │   │   └── widgets/          # AppWidgetHost manager + built-in Clock & Weather widgets
│       │   └── res/                  # Bundled Space Grotesk / Plus Jakarta / JetBrains Mono fonts & drawables
│       └── test/java/com/example/    # Unit & Robolectric Compose test suite
├── docs/                             # Official AETHER Launcher product website (GitHub Pages ready)
├── .github/workflows/
│   ├── android-build.yml             # CI verification (tests + debug APK artifact)
│   ├── release.yml                   # Automated tagged APK release publishing
│   └── pages.yml                     # GitHub Pages deployment workflow for docs/
├── gradle/libs.versions.toml         # Centralized Gradle Version Catalog
└── settings.gradle.kts
```

---

## 📋 Compatibility & Known Limitations

- **Supported Android Versions:** Android **8.0** (API 26) through Android **16** (API 36).
- **Weather Location:** Built-in weather is fixed to **Netrokona, Bangladesh** in **Celsius (°C)** by design so no GPS/location permissions are required.
- **Home Grid & Widget Backup Scope:** **Backup & Restore** exports and restores all launcher settings (`LauncherSettings` JSON); third-party Android AppWidget bindings (`appWidgetId`) remain tied to the local system `AppWidgetHost` and are not portable across devices.
- **Screen Lock Compatibility:** Double Tap to Sleep uses Android's Accessibility lock action on supported Android versions and falls back to a dim screen overlay if Accessibility is disabled.

---

## ❓ FAQ & Troubleshooting

<details>
<summary><strong>How do I set AETHER Launcher as my default home screen?</strong></summary>

Open **Settings → Advanced Settings → Default Home App Settings** inside AETHER Launcher, or navigate to **Android Settings → Apps → Default apps → Home app** and choose **AETHER Launcher**.

</details>

<details>
<summary><strong>Why do I see a black screen instead of full lock on Double Tap to Sleep?</strong></summary>

Android requires an enabled Accessibility Service to lock the screen programmatically without losing biometric unlock. Enable **AETHER Screen Lock** via **Settings → Advanced Settings → Accessibility Service Setup**, or disable **Double Tap to Sleep** in Gesture settings.

</details>

<details>
<summary><strong>Where are my settings backups saved?</strong></summary>

AETHER uses Android's native Storage Access Framework, so backups are saved directly to whichever folder or provider (Internal Storage, Google Files, Google Drive, etc.) you select in the system picker.

</details>

<details>
<summary><strong>Can I restore custom wallpaper images on a different phone?</strong></summary>

Settings JSON restores all configuration fields accurately. If you selected a custom local photo from internal storage on an old device, re-pick that photo in **Home Wallpaper Settings** or **App List Background** if the local path does not exist on the new device.

</details>

---

## 🤝 Contributing, License & Support

- **Website:** Official product showcase included in [`docs/`](docs/index.html) (publishable via GitHub Pages).
- **Bug Reports & Feature Requests:** [Open an Issue](https://github.com/exexevil/AETHER-Launcher/issues).
- **Pull Requests:** Contributions are welcome! Please run `./gradlew :app:testDebugUnitTest :app:assembleDebug` before opening a [Pull Request](https://github.com/exexevil/AETHER-Launcher/pulls).
- **License:** No standalone `LICENSE` file is currently committed in this repository; please contact [@exexevil](https://github.com/exexevil) for licensing inquiries.

<div align="center">

Made for Android customization enthusiasts by [@exexevil](https://github.com/exexevil).

</div>
