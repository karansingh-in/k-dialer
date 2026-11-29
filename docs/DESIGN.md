# DESIGN — Dialer (iOS-inspired Android presentation layer)

Single source of truth for visual decisions. Every layout, drawable and Kotlin
UI value must reference a token defined here. `docs/RECON.md` explains why the
Views/XML system is kept. The visual world is **pinned by the brief**: iOS
Phone information architecture and interaction rhythm, Inter type, Phosphor /
Lucide icons, iOS semantic colors. No concept exploration was needed.

Rejected alternative: the ui-ux-pro-max design-system search for a "mobile
phone dialer" returned a Minimalism/Swiss web palette (near-black + gold accent,
Plus Jakarta Sans). It conflicts with the pinned iOS tokens and is discarded.

## 1. Color

Android resources: `res/values/colors.xml`, `res/values-night/colors.xml`,
`res/values/colors-black.xml` (true-black variant selected by an opt-in
setting). All colors are semantic; raw hex appears only in this table and in
resource files, never in layouts or Kotlin.

### Light

| Role | Value |
|---|---|
| label | `#000000` |
| secondaryLabel | `#6E6E73` (60% opacity of label) |
| tertiaryLabel | `#AEAEB2` (30%) |
| separator | `#C6C6C8` (29%) |
| systemBackground | `#FFFFFF` |
| secondarySystemBackground | `#F2F2F7` |
| tertiarySystemBackground | `#FFFFFF` |
| groupedBackground | `#F2F2F7` |
| secondarySystemGroupedBackground | `#FFFFFF` |
| tertiarySystemGroupedBackground | `#F2F2F7` |
| fill / secondaryFill | `#E5E5EA` / `#D1D1D6` |
| systemBlue | `#007AFF` |
| systemGreen | `#34C759` |
| systemRed | `#FF3B30` |
| systemOrange | `#FF9500` |
| systemYellow | `#FFCC00` |
| systemTeal | `#30B0C7` |
| systemIndigo | `#5856D6` |
| systemPurple | `#AF52DE` |
| systemPink | `#FF2D55` |
| systemGray (2/3/4/5/6) | `#8E8E93` `#AEAEB2` `#C7C7CC` `#D1D1D6` `#E5E5EA` `#F2F2F7` |
| onAccent / whiteLabel | `#FFFFFF` |

### Dark

| Role | Value |
|---|---|
| label | `#FFFFFF` |
| secondaryLabel | `#EBEBF5` (60%) |
| tertiaryLabel | `#EBEBF5` (30%) |
| separator | `#38383A` (65% of `#545458`) |
| systemBackground | `#000000` |
| secondarySystemBackground | `#1C1C1E` |
| tertiarySystemBackground | `#2C2C2E` |
| groupedBackground | `#000000` |
| secondarySystemGroupedBackground | `#1C1C1E` |
| tertiarySystemGroupedBackground | `#2C2C2E` |
| fill / secondaryFill | `#2C2C2E` / `#3A3A3C` |
| systemBlue | `#0A84FF` |
| systemGreen | `#30D158` |
| systemRed | `#FF453A` |
| systemOrange | `#FF9F0A` |
| systemYellow | `#FFD60A` |
| systemTeal | `#40C8E0` |
| systemIndigo | `#5E5CE6` |
| systemPurple | `#BF5AF2` |
| systemPink | `#FF375F` |
| systemGray (2/3/4/5/6) | `#8E8E93` `#636366` `#48484A` `#3A3A3C` `#2C2C2E` `#1C1C1E` |

### True-black dark (OLED option)

Same as dark except: `systemBackground` `#000000`,
`secondarySystemBackground` `#101014`, `tertiarySystemBackground` `#1C1C1E`,
`groupedBackground` `#000000`, `secondarySystemGroupedBackground` `#101014`,
`tertiarySystemGroupedBackground` `#1C1C1E`, `fill` `#1C1C1E`,
`separator` `#2A2A2E`.

### Rules

- Tint / selected state uses `systemBlue` in both schemes. Destructive rows
  and the end-call button use `systemRed`.
- Call-state colors remain upstream values where they carry meaning:
  incoming green, outgoing blue/green, missed red (overridden in night already).
  They are mapped onto `systemGreen` / `systemBlue` / `systemRed` tokens.
- Material You dynamic color stays **opt-in only** via the existing Commons
  setting; default is the static iOS palette above. No new logic is added for it.
- Minimum 4.5:1 text contrast; tertiary labels are used only for non-essential
  hints, never as the sole carrier of information.

## 2. Typography

Typeface: **Inter** (SIL OFL 1.1), bundled under `res/font/`, weights 400/500/
600/700. No SF Pro, no SF Symbols, no Apple assets. Sizes are `sp` so system
font scaling and the app's existing font-size setting work. Letter spacing in
`sp` gives iOS-like tight tracking on large sizes.

| Named style | Size | Weight | Line height | Tracking |
|---|---|---|---|---|
| `LargeTitle` | 34 | 700 | 41 | -0.4 |
| `Title1` | 28 | 700 | 34 | -0.35 |
| `Title2` | 22 | 700 | 28 | -0.3 |
| `Title3` | 20 | 600 | 25 | -0.25 |
| `Headline` | 17 | 600 | 22 | -0.15 |
| `Body` | 17 | 400 | 22 | -0.1 |
| `Callout` | 16 | 400 | 21 | -0.1 |
| `Subhead` | 15 | 400 | 20 | -0.05 |
| `Footnote` | 13 | 400 | 16 | 0 |
| `Caption1` | 12 | 400 | 16 | 0 |
| `Caption2` | 11 | 400 | 13 | +0.1 |

Rules: never ad-hoc `textSize`; use a style resource. Keypad digits use
`Title1`/`LargeTitle`; letter sublabels use `Caption1`. At 200% font scale,
large titles collapse to inline titles and rows wrap without clipping.

## 3. Spacing and layout

4dp grid. Tokens: `space_0=0`, `space_2=2`, `space_4=4`, `space_8=8`,
`space_12=12`, `space_16=16`, `space_20=20`, `space_24=24`, `space_32=32`,
`space_44=44`, `space_64=64`.

- Standard horizontal margin: **16dp** on phone; 20dp on 600dp+ width.
- Minimum touch target: **44dp** (48dp is acceptable where upstream already
  uses it); minimum 8dp between adjacent targets.
- Grouped list inset: 16dp on phone, 20dp on tablet; row height >= 44dp,
  standard 52dp with avatar.
- Respect window insets (status/nav/cutout/IME). Keep existing Commons
  edge-to-edge handling; do not disable it.
- Responsive: compact width keeps the bottom tab bar; 600dp+ uses the same
  content with wider insets and a max content width of 720dp centered; no
  horizontal scrolling. Keep `configChanges` and orientation locks as upstream.

## 4. Shape and elevation

| Token | Value |
|---|---|
| `radius_sm` | 8dp |
| `radius_control` | 12dp |
| `radius_card` | 14dp |
| `radius_grouped` | 16dp |
| `radius_pill` | 999dp |

- Grouped lists and cards: 10–16dp continuous corners, 1px separators inset
  to the text start, no drop shadows.
- Buttons: fully rounded (pill) or 12dp. Keypad digits: circular or soft-square
  with a subtle fill, no heavy Material elevation or large ripple.
- Layering uses background fills and hairline separators, not elevation.

## 5. Materials

- Translucent navigation/action bars: background tint at ~90% opacity over a
  blur. API 31+: `RenderEffect.createBlurEffect` on the bar's background with a
  solid `#F2F2F7E6` / `#1C1C1EE6` fallback below API 31.
- Sheets: `secondarySystemGroupedBackground` with a small grabber view,
  dimmed backdrop, rounded top corners 16dp.
- Never blur a scrolling list's content; only fixed bars and sheet backdrops.
  If a frame drop is observed, fall back to the solid tint.

## 6. Motion

- Spring-based, interruptible, 200–350ms. Use `SpringAnimation` where
  available with damping ratio ~0.8; otherwise `FastOutSlowInInterpolator`.
- Push: slide in from trailing edge + slight fade; pop reverses. Sheets slide
  up and dim the backdrop. Keypad press: scale 0.94 → 1.0 over 180ms.
- Large title collapses to inline title while scrolling; interruption mid-
  scroll must settle at the correct state.
- Respect the system "remove animations" setting (`Settings.Global.ANIMATOR_DURATION_SCALE`):
  use instant transitions when disabled. Do not change the existing
  `configChanges` handling.

## 7. Haptics

- Keypad tap: `HapticFeedbackConstants.KEYBOARD_TAP`.
- Toggle/selection: `HapticFeedbackConstants.CONTEXT_CLICK`.
- Call connect/confirm: `HapticFeedbackConstants.CONFIRM` (API 30+) with a
  `VIBRATE` fallback; decline/failure: `REJECT` or `VIBRATE` fallback.
- Respect the app's existing vibration/haptic setting; never add a new
  permission or override the system setting.

## 8. Accessibility

- 4.5:1 minimum for text; 3:1 for large text and essential UI boundaries.
- Every icon-only control has a TalkBack `contentDescription` matching the
  existing long-press tooltip text. Keep upstream labels where they exist.
- Font scaling to 200% without truncation; use `sp`, ellipsis and multi-line
  where needed; test with `settings put system font_scale 2.0`.
- RTL: symmetric padding, arrow/chevron mirroring, preserve upstream RTL icon
  swaps in call UI. Use `start`/`end`, never `left`/`right`.
- Touch targets >= 44dp; focus order follows visual order; no decorative
  focusable views.

## 9. Iconography

Phosphor or Lucide vector drawables only, 24dp optical size, 2dp stroke,
`viewportWidth/Height=24`, tinted via `system*` tokens. No filled Material
icons mixed in. The existing upstream call/contact icons are retained as an
interim fallback only where a permissive replacement is not yet available;
remove the Fossify launcher artwork in the rebrand.

## 10. Component contract (Phase 2, built from tokens only)

1. **Large-title collapsing nav bar** — `LargeTitle` at rest, `Headline`
   inline when collapsed, trailing search/action icons.
2. **Bottom tab bar** — translucent, icon + `Caption2` label, selected
   `systemBlue`, missed-call badge, 44dp targets, safe-area padding.
3. **Grouped inset list** — sections with `Footnote` uppercase headers,
   rounded `radius_grouped` containers, hairline separators, chevrons, detail
   text, destructive style in `systemRed`.
4. **Swipe actions** — reveal with call (green), message (blue), delete (red);
   spring settle, no layout jumps.
5. **Search field** — rounded `radius_control`, `systemGray6` fill, "Search"
   placeholder and a "Cancel" affordance, always >= 44dp tall.
6. **Action sheet / alert** — bottom sheet with grabber vs centered alert with
   stacked buttons; destructive action last and red.
7. **Sheet presentation** — grabber, dimmed backdrop, drag-to-dismiss.
8. **Keypad** — round/soft-square keys, `Title1` digits, `Caption1` letters,
   large circular `systemGreen` call button, `systemRed` end call.
9. **Avatar** — photo or monogram on a deterministic gradient, consistent
   sizes (40/52/72dp).
10. **Segmented control** — All / Missed in Recents, `radius_control` track,
    white/surface thumb with subtle shadow only.

## 11. Verification rule

No screen is complete until it is built and screenshotted in light, dark,
true-black, 200% font scale, phone and tablet widths, and compared to these
tokens. Evidence goes under `docs/screenshots/`.
