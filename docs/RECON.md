# RECON — Dialer (fork of Fossify Phone)

Status: Phase 0. Read-only recon. No app code has been changed.
Date: 2026-11-29. Branch: `feat/ios-redesign`.

## 0. Source and baseline

- Repo cloned from `https://github.com/karansingh-in/k-dialer` at `eb1d3859`.
  It is an unmodified fork of **Fossify Phone** (`org.fossify.phone`), not a
  separate codebase. Upstream identity stays GPL-3.0.
- Baseline build command (exact, unmodified): `.\gradlew.bat assembleFossDebug`
  (Gradle wrapper 9.8.2, JDK 21 Temurin). Result recorded in §9.
- Toolchain present: JDK 21, Android SDK platforms 35/36/37, build-tools
  34.0.0–37.0.0, adb 1.0.41, emulator image `android-36 / google_apis_playstore
  / x86_64`. No device was booted at recon time. Figma MCP is configured but
  the partner confirmed there are **no Figma frames**; the written spec is the
  source of truth.
- Decisions from the partner: app name **Dialer** (placeholder), applicationId
  **`com.karansingh.dialer`**, design from spec, no Figma.

### Rebrand scoping decision (important)

`applicationId` changes to `com.karansingh.dialer` (debug: `.debug`). The Kotlin
package **stays `org.fossify.phone`** and the AGP `namespace` stays
`org.fossify.phone`, because ~59 Kotlin files explicitly import
`org.fossify.phone.R` and the manifest hardcodes
`org.fossify.phone.activities.CallActivity`. Moving the package would be a
large, behaviour-neutral rewrite with high regression risk. Change
`gradle.properties` `APP_ID` and set `namespace` independently in
`app/build.gradle.kts` (small build-file edit). Keep Commons package
`org.fossify.commons` untouched.

## 1. Module layout and build system

Single `:app` module. No Compose. Key files:

| File | Fact |
|---|---|
| `gradle/libs.versions.toml` | AGP 9.4.1, Kotlin 2.4.20, Commons 7.1.3, minSdk **26**, targetSdk **36**, compileSdk **36**, Java/Kotlin JVM target 17 |
| `gradle.properties` | `APP_ID=org.fossify.phone`, `VERSION_NAME=1.11.1`, `VERSION_CODE=22`, `android.nonTransitiveRClass=false` |
| `app/build.gradle.kts` | `viewBinding = true`, `buildConfig = true`, locale config generation on, language split off; flavors `foss`/`gplay`; debug suffix `.debug`; release minify + resource shrink on; lint `abortOnError=true`, `checkReleaseBuilds=false`, baseline file configured |
| `app/src/{main,debug,foss,gplay}` | Only flavor **resource** overlays (`bools.xml` / `strings.xml`); no flavor-specific Kotlin |

Dependencies (all existing; no new ones planned): Fossify Commons (prebuilt
AAR, **source not in repo**), indicator-fast-scroll, autofit-text-view,
kotlinx-serialization-json, EventBus, libphonenumber, geocoder, detekt plugins.
No network/analytics SDKs.

## 2. How the UI is built

**Views + XML + ViewBinding.** No Jetpack Compose, no Navigation component,
no Fragments for the main UI. `app/src/main/kotlin` has 59 Kotlin files;
`app/src/main/res` has 167 XML files, of which 24 are layouts in
`res/layout` and 83 are `values*` locale directories (~77 app strings + ~20
`donottranslate`).

The "fragments" are custom `View`s (`RelativeLayout` subclasses) hosted in a
legacy `androidx.viewpager.widget.ViewPager` with a Material `TabLayout` and a
`PagerAdapter`. They are inflated by XML root tags
(`org.fossify.phone.fragments.ContactsFragment`, etc.).

Most visual state is applied **at runtime in Kotlin**, not in XML:
`getProperTextColor()`, `getProperPrimaryColor()`, `getProperBackgroundColor()`,
`applyColorFilter()`, `getColoredDrawableWithColor()`, `setTextColor(...)`,
`backgroundTint`, re-applied in `onResume()`/`setupColors()` hooks. Any XML-only
restyle will be silently overwritten unless these hooks are updated together.

## 3. Screen / component inventory

### 3a. Activities (app-owned, all extend app `SimpleActivity` → Commons `BaseSimpleActivity`)

| Activity | Role |
|---|---|
| `SplashActivity` | Launcher entry (`BaseSplashActivity`) → `MainActivity`, finishes |
| `MainActivity` | Bottom `TabLayout` + `ViewPager`: Contacts / Favorites / Recents; search, FAB → dialpad, menu (settings, about, sort, filter, visible tabs, clear history) |
| `DialpadActivity` | Standalone keypad, contact suggestions, DTMF tones/haptics, speed dial, `ACTION_DIAL` / `tel:` handling; portrait-locked |
| `DialerActivity` | Transparent no-UI `ACTION_CALL` trampoline; default-dialer + blocked-number checks; TelecomManager call; always finishes |
| `CallActivity` | Full-screen incoming/ongoing call: swipe-to-answer, in-call controls, in-call dialpad (shared `dialpad.xml`), audio-route sheet, proximity/wake locks, lock-screen flags; `singleTask`, `excludeFromRecents`, portrait, `showOnLockScreen` |
| `ConferenceActivity` | Conference participant list; split/disconnect |
| `SettingsActivity` | All preferences: colors, language, tabs, dialpad, calls, import/export, speed dial, blocked numbers |
| `ManageSpeedDialActivity` | Slots 1–9, contact picker, multi-number radio dialog |

Commons-owned activities declared in the manifest: `AboutActivity`,
`CustomizationActivity`, `ManageBlockedNumbersActivity`. Twenty launcher
icon `activity-alias` entries target `SplashActivity`; only `.Green` enabled.

### 3b. "Fragments" (custom Views)

`fragments/MyViewPagerFragment.kt` (`RelativeLayout`) is the base for
`ContactsFragment`, `FavoritesFragment`, `RecentsFragment`. It handles
color setup, search, font-size changes and action-mode teardown. Layout roots:
`fragment_contacts.xml`, `fragment_favorites.xml`, `fragment_recents.xml`
(the first two `<include layout="@layout/fragment_letters_layout">`).

### 3c. Dialogs (app-owned)

`DynamicBottomSheetChooserDialog` (audio routes, extends Commons
`BaseBottomSheetDialogFragment`), `SelectSIMDialog` (SIM picker + "always use"
checkbox, inflates Commons `@layout/radio_button`), `SelectContactDialog`,
`ManageVisibleTabsDialog`, `FilterContactSourcesDialog`,
`ShowGroupedCallsDialog`, `ChangeSortingDialog`, `ExportCallHistoryDialog`.
All but the first are plain `AlertDialog` builders using `setupDialogStuff(...)`.

### 3d. Adapters

`ViewPagerAdapter` (PagerAdapter), `ContactsAdapter` (Commons
`MyRecyclerViewAdapter`; list/grid rows via Commons databinding layouts,
CAB, drag reorder, pinch zoom), `RecentCallsAdapter` (Commons
`MyRecyclerViewListAdapter` + DiffUtil; date headers, overflow popup, SIM and
missed-call colors, geocoding), `SpeedDialAdapter`, `ConferenceCallsAdapter`,
`FilterContactSourcesAdapter`.

### 3e. Custom views defined in app code

Only `MyViewPagerFragment`. Everything else "custom" in XML is from Commons or
third-party libs.

### 3f. Services / receivers (do not touch)

`services/CallService` (`InCallService`, `BIND_INCALL_SERVICE`,
`IN_CALL_SERVICE_UI=true`), `services/SimpleCallScreeningService`
(`CallScreeningService`, blocking), `receivers/CallActionReceiver`
(accept/decline from notification).

### 3g. Layouts

Screens: `activity_main.xml`, `activity_call.xml` (518 lines, includes
`dialpad.xml`), `activity_dialpad.xml` (includes `dialpad.xml`),
`activity_settings.xml` (486 lines, 5 Commons `divider` includes),
`activity_manage_speed_dial.xml`, `activity_conference.xml`.
Shared: `dialpad.xml` (hardcoded digit/letter text, runtime backgrounds),
`fragment_letters_layout.xml` (merge), `layout_simple_recycler_view.xml`,
`call_notification.xml` (RemoteViews). Rows: `item_recent_call.xml`,
`item_recents_date.xml`, `item_speed_dial.xml`, `item_conference_call.xml`,
`item_filter_contact_source.xml`. Seven `dialog_*.xml` content views.

## 4. Navigation structure

- Splash → Main (startActivity + finish).
- Main tabs are ViewPager pages, not Fragment transactions; `offscreenPageLimit=2`.
  Default tab from `Config.defaultTab`; a missed-call `ACTION_VIEW` forces the
  last tab. Tab custom views come from Commons `@layout/bottom_tablayout_item`.
- Main → Dialpad: FAB, dynamic launcher shortcut, external `ACTION_DIAL`/`tel:`.
- Main → Settings → About / Customization / ManageBlockedNumbers /
  ManageSpeedDial. Up navigation via `android:parentActivityName`.
- CallActivity launched by `CallService`, `CallActionReceiver` and notification
  PendingIntents using `FLAG_ACTIVITY_BROUGHT_TO_FRONT | NEW_TASK |
  REORDER_TO_FRONT`; `singleTask` in manifest. CallActivity → ConferenceActivity.
- Back handling uses Commons `onBackPressedCompat()` hooks; call teardown uses
  `finishAndRemoveTask()`. `DialerActivity` is a one-shot transparent trampoline.

**Constraint:** all of this navigation, intent filters, launch modes and flags
must remain byte-for-byte equivalent in behaviour. Only presentation changes.

## 5. Every place Commons controls UI

### Base classes
- App `SimpleActivity : BaseSimpleActivity` — inherited by all 7 app activities;
  owns edge-to-edge, top app bar, menu/scroll listener, `updateTextColors`,
  `onBackPressedCompat`, permission handling, default-dialer checks, toasts,
  `baseConfig`, `viewBinding`.
- `SplashActivity : BaseSplashActivity`.
- `DynamicBottomSheetChooserDialog : BaseBottomSheetDialogFragment`.
- App `Config : BaseConfig` — accent color, theme, font size, sorting, blocked
  numbers.
- Application class in manifest: `org.fossify.commons.FossifyApp`
  (owns Material You / dynamic color behaviour; no app code references those APIs).

### Commons dialogs actually shown
`ConfirmationDialog` (clear history, block, delete, remove), `RadioGroupDialog`
(column count, sorting, speed dial), `ChangeViewTypeDialog`,
`ChangeDateTimeFormatDialog`, `CallConfirmationDialog`,
`PermissionRequiredDialog`, plus Commons `SimpleListItemAdapter` inside the
local bottom sheet. Not used: `SimpleListDialog`, `ColorPickerDialog`,
`FilePickerDialog`.

### Commons adapters / helpers
`MyRecyclerViewAdapter`, `MyRecyclerViewListAdapter`, `ItemTouchHelperContract`,
`ItemMoveCallback`, `StartReorderDragListener`, `MyGridLayoutManager`,
`MyLinearLayoutManager`, Commons databinding rows
`ItemContactWithoutNumberBinding` / `ItemContactWithoutNumberGridBinding`;
`ContactsHelper`, `SimpleContactsHelper`, `KeypadHelper`, `RecentsHelper`,
`Converters`, model classes (`Contact`, `PhoneNumber`, `ContactSource`…),
version helpers, constants (`TAB_*`, `SORT_BY_*`, `VIEW_TYPE_*`, `FONT_SIZE_*`,
`PERMISSION_*`, etc.), and a large extension-function surface (colors,
visibility, formatting, intents, permissions, haptics).

### Commons custom views in app XML
`MySearchMenu`, `MyViewPager`, `MyFloatingActionButton`, `MyAppBarLayout`,
`MyRecyclerView`, `MyTextView`, `MyEditText`, `MyMaterialSwitch`,
`MyAppCompatCheckbox`, `MyCompatRadioButton`, `MyTextInputLayout`,
`PurchaseThankYouItem`. Third-party: `FastScrollerView` /
`ThumbView` (indicator-fast-scroll), Material `TabLayout`, `MaterialToolbar`,
`CircularProgressIndicator`.

### Theming system
- App `values/styles.xml` defines only `AppTheme` (parent `AppTheme.Base` from
  Commons) plus three local dialpad styles. **No `themes.xml` locally.**
- Commons supplies `AppTheme.Base`, `SplashTheme`, `Theme.Transparent`, all
  `Settings*` styles, `AppTheme.ActionBar.TitleTextStyle`, and generic
  dimensions/colors (`activity_margin`, `normal_margin`, `color_primary`,
  `background`, `pressed_item_foreground`, `md_*` palette).
- App `values/colors.xml` defines only `ripple_foreground` +
  `color_incoming_call` / `color_outgoing_call` / `color_missed_call`;
  `values-night/colors.xml` overrides the three call-state colors.
- Accent/theme values are read at runtime from Commons `BaseConfig`, not from
  app resources.

### Restyling strategy for Commons-owned UI
`android.nonTransitiveRClass=false` means app resources can **shadow** Commons
resources with the same name. Lowest-risk path, in order:

1. Shadow Commons **colors, dimensions, styles, strings and small layouts**
   (`divider`, `radio_button`, `bottom_tablayout_item`, `item_simple_list`)
   from `app/src/main/res/values*` — no code change.
2. Replace Commons **custom-view tags** in app-owned XML with app-owned
   equivalents only where the visual change requires it, preserving IDs so
   Kotlin bindings and extension calls keep working.
3. Replace Commons **dialog call sites** one screen at a time with local
   action-sheet/alert components built in Phase 2. Keep the same callbacks and
   permission flows.
4. Vendor **only** the specific Commons piece if a structural change is
   impossible by overriding — keep its GPL header and note the origin. Do not
   fork the whole library. Do not do this for `BaseSimpleActivity`/`FossifyApp`.
   If a UI change appears to require changing telephony logic, **stop and ask**.

## 6. Risks

1. Programmatic recoloring in `onResume`/`setupColors` overrides static XML —
   must be audited per screen.
2. Hardcoded colors in XML/Kotlin: `activity_call.xml` (`cardview_shadow_start_color`,
   `md_red`, `md_grey_black`), `item_recent_call.xml`, four toolbars using
   `color_primary`, FAB tint, `CallActivity.kt:321-322` call-state colors,
   `RecentCallsAdapter.kt` cached colors.
3. Commons base classes own edge-to-edge, insets, top app bar, menu colors and
   back behaviour; replacing them risks regressions.
4. Manifest constraints: `configChanges`, portrait locks on Call/Dialpad,
   `singleTask`/`excludeFromRecents`/`showOnLockScreen` on CallActivity,
   transparent DialerActivity, `android:theme` on application/Splash/Dialer.
5. Call path: swipe-to-answer geometry, RTL icon swap, wake/proximity locks,
   notification `RemoteViews` with mutable PendingIntents. Do not disturb.
6. Accessibility: `contentDescription` and long-press tooltips on call buttons;
   marquee/truncation in recent-call rows; TalkBack labels must survive.
7. 82 translated locales; shadowing Commons strings means owning translations.
   Prefer adding new app strings with English fallback over renaming IDs.
8. Dialpad digits/letters are hardcoded with locale-specific runtime letters
   and dp-sized letter text — font scaling to 200% needs care.
9. Fast scroller wiring is in four places; new list UI must re-wire or cleanly
   remove it.
10. Release minify + resource shrink: XML-only custom views need ProGuard keep
    rules if referenced only by XML.
11. Commons 7.1.3 is an external floating artifact; resource shadowing depends
    on its internal resource names and can drift on upgrade.
12. **No tests exist** (`src/test`, `src/androidTest` absent). Phase 4 must add
    the requested UI tests; until then verification is emulator-based.

## 7. Decision: keep Views or migrate to Compose?

**Decision: keep the Views/XML system and restyle it. No big-bang rewrite; no
screen-by-screen Compose migration either for now.**

Why this is the lower-regression option:

- The app has zero tests, so a rewrite has no safety net.
- All 7 activities are coupled to Commons `BaseSimpleActivity`, which owns
  permissions, default-dialer flow, edge-to-edge, theming and back handling.
  Compose migration would require either interop with those base classes or
  reimplementing them — both change behaviour.
- Adapters use Commons databinding rows, `MyRecyclerView` selection/CAB, drag
  reorder and pinch zoom; four of them drive core call/contact features.
- Visual state is applied programmatically in many `onResume`/`setupColors`
  hooks; a parallel Compose UI would fight those hooks.
- The lock-screen call UI, swipe-to-answer animation and notification
  `RemoteViews` are especially risky to port.
- The requested design (large titles, grouped lists, translucent bars, sheets,
  keypad, action sheets) is fully achievable with custom Views + drawables +
  resource overlays. Compose offers no functional benefit here.

Compose can be considered later, screen by screen, only after Phase 4 tests
exist. This decision is recorded here as required; no code has been written.

## 8. Manifest permission baseline (for final diff)

Upstream `app/src/main/AndroidManifest.xml` `<uses-permission>` set, in order:
`READ_CONTACTS`, `WRITE_CONTACTS`, `READ_PHONE_STATE`, `CALL_PHONE`,
`CALL_PRIVILEGED`, `READ_CALL_LOG`, `WRITE_CALL_LOG`, `WAKE_LOCK`,
`ANSWER_PHONE_CALLS`, `FOREGROUND_SERVICE`, `MANAGE_OWN_CALLS`,
`MODIFY_AUDIO_SETTINGS`, `RECORD_AUDIO`, `SYSTEM_ALERT_WINDOW`,
`android.telecom.action.CONFIGURE_PHONE_ACCOUNT`, `VIBRATE`,
`POST_NOTIFICATIONS`, `READ_SYNC_SETTINGS`, `USE_FULL_SCREEN_INTENT`, plus a
`tools:node="remove"` for `USE_FINGERPRINT`. **This set must be unchanged at
the end** (rebrand-only manifest changes allowed). `<queries>` keeps the two
`org.fossify.contacts` package entries and the AccountAuthenticator intent —
they are functional (contact accounts / opening Contacts), not new access.

## 9. Baseline build proof

Command: `.\gradlew.bat assembleFossDebug`

**Attempt 1** (`--stacktrace`, 10-minute harness timeout): downloaded Gradle
9.8.2, configured `:app`, completed resource generation, databinding, R file
generation and dependency dexing, then reached `:app:compileFossDebugKotlin`.
Output contained only pre-existing deprecation warnings (e.g.
`FLAG_SHOW_WHEN_LOCKED`, `Handler()`, `adapterPosition`) and the two expected
warnings about Jetifier deprecation and the unsigned build. The command was
killed by the harness timeout (exit 143), not by a compiler or task error.
No APK was produced.

**Attempt 2 (baseline proof)**: same command with a 30-minute harness timeout.

```
> Task :app:packageFossDebug
> Task :app:createFossDebugApkListingFileRedirect
> Task :app:assembleFossDebug
BUILD SUCCESSFUL in 2m 10s
42 actionable tasks: 23 executed, 19 up-to-date
```

APK: `app\build\outputs\apk\foss\debug\phone-22-foss-debug.apk` (33.3 MB, unsigned
debug build). Warnings are pre-existing: Jetifier deprecation, no signing
config, deprecated platform APIs in upstream Kotlin, an ineffective Samsung
permission-removal tag, and an unstrippable third-party `.so`. None are errors
and none were introduced by this fork. **Phase 0 baseline passes.**
