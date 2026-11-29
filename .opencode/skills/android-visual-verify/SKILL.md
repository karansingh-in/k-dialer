---
name: Android Visual Verify
description: Build, install, screenshot, and compare the Dialer app against the design spec on an emulator. Use whenever UI work needs visual proof before it can be called done.
---

# Android Visual Verify

No screen is done until it has been built, installed, and inspected in all
required states. Save proof under `docs/screenshots/<screen>/`.

## Baseline command

```powershell
.\gradlew.bat assembleFossDebug
```

Other flavors: `assembleGplayDebug`, `assembleFossRelease`, `assembleGplayRelease`.

## Device

An Android 36 (API 36) google_apis_playstore x86_64 image is installed.
Start it with the AVD manager or the emulator binary, then confirm:

```powershell
adb devices
```

## Install and launch

```powershell
adb install -r app\build\outputs\apk\foss\debug\phone-22-foss-debug.apk
adb shell monkey -p com.karansingh.dialer.debug -c android.intent.category.LAUNCHER 1
```

## Screenshots

```powershell
adb shell screencap -p /sdcard/shot.png
adb pull /sdcard/shot.png docs\screenshots\<screen>\<variant>.png
```

Capture at minimum: light, dark, true-black dark, 200% font scale, and a
small + tablet width. Use `adb shell settings put system font_scale 2.0` for
large text and `settings put secure ui_night_mode 2` for dark mode (restore
afterwards). A Mobile MCP server (`mobile-mcp`) is configured for structured
snapshots and taps when a live session is available.

## Compare

For each screenshot check against `docs/DESIGN.md`: token colors, Inter type
scale, 4dp spacing, 16dp margins, 44dp touch targets, separator layering
instead of heavy elevation, and no clipped text. Record findings and fixes in
`docs/QA.md`. Re-capture after fixing.
