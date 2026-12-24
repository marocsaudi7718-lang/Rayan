# Mar OS 11.5

**Mar OS 11.5** is a native Android home-screen launcher (`android.intent.category.HOME`) featuring an original translucent glass aesthetic inspired by iOS, custom generated wallpapers, live device telemetry widgets, and seven interactive built-in apps.

## Download

- **[Download Mar-OS-11.5.apk (2.4 MB)](https://github.com/marocsaudi7718-lang/Rayan/raw/refs/tags/v11.5/releases/Mar-OS-11.5.apk)** — R8-minified, aligned, and signed with the Android debug key for sideloading (Android 8.0+ / API 26+).
- SHA-256: `33059f6e7bdada8a71a886fe249b924575f23b9c707b0fdd69d6e4bf0e1f5672`

## Highlights

- **Real Android Home Launcher**: Set Mar OS 11.5 as your default home screen from **Settings → Set as Default Launcher** (supports Android 10+ `RoleManager.ROLE_HOME` and Home Settings fallback). Enumerates installed apps on Android 11+ with automatic package add/remove updates.
- **Custom Mar OS 11.5 Design System**:
  - 4 bundled original studio wallpapers: **Oasis Glass**, **Atlas Dusk**, **Pearl Mist**, and **Titanium Arc** (plus **Device Wallpaper** pass-through).
  - Adaptive **Match Wallpaper / Light / Dark** theme modes, 5 accent colors (**Ice Azure**, **Oasis Teal**, **Atlas Amber**, **Sand Coral**, **Titanium**), 3 icon finishes (**Mar Glass**, **Vibrant**, **Minimal Mono**), adjustable grid (`4×5`, `4×6`, `5×6`), label visibility toggle, and frosted dock opacity slider.
- **Launcher Surface & Gestures**:
  - **Today Page** (world clock strip, pinned note widget, storage bar, quick Control Center card).
  - **Home Grids** with live Clock/Calendar and Battery/RAM/Storage widgets plus floating frosted glass dock.
  - **App Library** with auto-categorized folders and instant search filtering.
  - **Mar Island Pill** expanding to show battery status, active torch, or live synced countdown timer.
  - **Control Center** with real Wi-Fi/Cellular/Bluetooth/Airplane settings links, window brightness slider, real media volume slider, hardware flashlight toggle, theme switch, and quick app tiles.
  - **Spotlight Search** (swipe down on Home) with instant app filtering, note lookup, live inline math evaluator (e.g. `24*15`), and Safari web search.
  - **Long-Press Context Menu** to open, pin/unpin from dock, reorder icons, open app info, or uninstall external apps.

## Seven Built-In Apps

1. **Settings** — Wallpaper studio, appearance/grid customization, default launcher role button, real device info, and gesture guide.
2. **Calculator** — Precision basic & scientific calculator (`sin`, `cos`, `tan`, `ln`, `log`, `√`, `^`, `π`, parentheses) with persisted calculation history.
3. **Notes** — Pinned notes, search, checklist insertion (`☐`), auto-save editor, Android Share Sheet integration.
4. **Clock** — World Clock city manager, Alarms CRUD, millisecond Stopwatch with laps, and Timer synced live into the Mar Island pill.
5. **Messages** — Local conversation threads, compose dialog, bubble reactions, interactive **Mar Assistant** replies (`tips`, `time`, `battery`, `wallpaper`), and direct handoff to Android SMS (`smsto:`).
6. **Safari** — Embedded `WebView` with HTTPS defaults, thumb-friendly bottom address/search bar, Favorites Start Page, bookmarks, share button, and multi-tab switcher.
7. **Camera** — Real Android `Camera2` live preview with front/rear camera toggle, flash, timer (`3s`/`10s`), rule-of-thirds grid, JPEG capture, mini gallery viewer, and export to device Photos (`MediaStore`).

## Build from Source

Requires JDK 17+ and Android SDK 35.

```bash
./gradlew assembleDebug
```

Debug APK output path:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Install on an Android Phone

1. Copy `app-debug.apk` to your Android device (or run `adb install -r app/build/outputs/apk/debug/app-debug.apk`).
2. Allow installing unknown apps if prompted.
3. Open **Mar OS 11.5 → Settings → Set as Default Launcher** and select **Mar OS 11.5**.
