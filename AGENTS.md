# Dialer — agent instructions

iOS-inspired presentation layer over an unmodified fork of **Fossify Phone**
(GPL-3.0). Functionality must stay identical. Only presentation changes.
Full recon: `docs/RECON.md`. Design tokens: `docs/DESIGN.md` (Phase 1).

## Build / test / verify

```powershell
# Baseline / primary build (unmodified upstream proof + ongoing verification)
.\gradlew.bat assembleFossDebug
.\gradlew.bat assembleGplayDebug
.\gradlew.bat assembleFossRelease
.\gradlew.bat assembleGplayRelease
# Release APKs are unsigned by default and Android will refuse to install them.
# Sign them before install (defaults to the local debug keystore for testing):
.\scripts\sign-release.ps1
.\gradlew.bat lintFossDebug
.\gradlew.bat detekt
```

APK: `app\build\outputs\apk\foss\debug\phone-22-foss-debug.apk`
Debug applicationId: `com.karansingh.dialer.debug`

Install + launch on emulator:

```powershell
adb devices
adb install -r app\build\outputs\apk\foss\debug\app-foss-debug.apk
adb shell monkey -p com.karansingh.dialer.debug -c android.intent.category.LAUNCHER 1
```

Screenshots and comparison procedure: `.opencode/skills/android-visual-verify/SKILL.md`.
There are no upstream tests; Phase 4 adds UI tests.

## Architecture (from recon)

- Single `:app` module, **Views + XML + ViewBinding**, no Compose, no
  Navigation component. minSdk 26 / targetSdk 36 / compileSdk 36,
  Kotlin 2.4.20, AGP 9.4.1, Commons 7.1.3 (prebuilt AAR).
- Main screen = legacy `ViewPager` + Material `TabLayout`; the three tabs are
  custom `RelativeLayout` "fragments", not AndroidX Fragments.
- 7 app activities, all extending app `SimpleActivity : BaseSimpleActivity`
  (Commons). Commons also owns `FossifyApp`, `AboutActivity`,
  `CustomizationActivity`, `ManageBlockedNumbersActivity`, dialogs, adapters,
  custom views, theming, colors and most extensions.
- Most colors/text sizes are applied **at runtime** in `onResume` /
  `setupColors`; XML-only changes can be overwritten. Audit those hooks.
- Telecom path: `CallService` (`InCallService`), `SimpleCallScreeningService`,
  `CallActionReceiver`, `DialerActivity` trampoline, `CallActivity` with
  `singleTask` + `showOnLockScreen` + portrait lock + swipe-to-answer.
- **Views decision:** keep Views and restyle; no big-bang Compose rewrite.
  See `docs/RECON.md` §7.

## Hard constraints

1. GPL-3.0. Keep LICENSE and all existing copyright headers. Credit Fossify
   Phone as upstream in README/NOTICE. Vendored Commons parts keep GPL headers.
2. Rebrand: name **Dialer** (placeholder), applicationId
   **`com.karansingh.dialer`**, original launcher artwork (no Fossify or Apple
   logos). Kotlin package stays `org.fossify.phone` to avoid a risky rename.
3. Privacy: zero new permissions, zero network access, zero analytics/SDKs.
   Manifest permission set must match upstream exactly (baseline in
   `docs/RECON.md` §8). Diff at the end and report.
4. Never modify telephony/business logic: default-dialer role, InCallService,
   call state, contacts/call-log queries, blocking, speed dial, SIM handling,
   backup/export. If a UI change seems to need logic changes, **stop and ask**.
5. No SF Pro, SF Symbols or Apple assets. Typeface: **Inter** (OFL) as a
   bundled resource font. Icons: **Phosphor or Lucide** vector drawables,
   consistent stroke/optical size.
6. Mobile-first responsive: 4dp grid, 16dp margins, 44dp minimum touch
   targets, 200% font scale without clipping, RTL, 4.5:1 contrast, TalkBack.
7. Small atomic commits on `feat/ios-redesign`. Never mark a phase done
   without build output + screenshots.

## Design token summary (full spec in docs/DESIGN.md)

- **Color**: iOS semantic roles — label, secondaryLabel, tertiaryLabel,
  separator, systemBackground, secondarySystemBackground, groupedBackground,
  fill — with light, dark and true-black dark. Accent blue `0A84FF`/`007AFF`.
  Material You dynamic color is opt-in, never default.
- **Type**: Inter — Large Title 34, Title 1 28, Title 2 22, Title 3 20,
  Headline 17 semibold, Body 17, Callout 16, Subhead 15, Footnote 13,
  Caption 12/11. Tight tracking at >= 20.
- **Shape**: cards/grouped lists 10–16dp, buttons 12dp or fully round;
  separators and layering over heavy elevation/ripples.
- **Materials**: translucent blur bars (RenderEffect API 31+, solid fallback)
  without scroll jank.
- **Motion**: spring, interruptible, 200–350ms; push/pop and sheets; respect
  "remove animations".
- **Haptics**: light tap on keypad, selection tick on toggles, success/warning
  on call actions; respect the setting.

## Skills

- `.opencode/skills/ios-design-tokens` — token/typography reference
- `.opencode/skills/android-visual-verify` — build/install/screenshot/compare
- `.opencode/skills/gpl-compliance` — license/attribution/rebrand checklist
