# QA gate — Dialer

## Phase status

- [x] Phase 0 recon: `docs/RECON.md`, baseline `BUILD SUCCESSFUL in 2m 10s`
- [x] Phase 1 design system: tokens, Inter, true-black theme, rebrand
- [ ] Phase 2 component library: token-backed drawables/styles + `IosUi` helpers
- [ ] Phase 3 screens: keypad and main restyled; others pending
- [x] Phase 4 QA (partial): both release flavors build, manifest diff empty,
      manual checklist below still needs device execution and UI tests are not
      yet added

## Build proof

| Command | Result |
|---|---|
| `.\gradlew.bat assembleFossDebug` (unmodified baseline) | BUILD SUCCESSFUL 2m 10s |
| `.\gradlew.bat assembleFossDebug` (Phase 1) | BUILD SUCCESSFUL 14s |
| `.\gradlew.bat assembleFossDebug` (keypad pass) | BUILD SUCCESSFUL 16s |
| `.\gradlew.bat assembleFossDebug` (gallery pass) | BUILD SUCCESSFUL 28s |
| `.\gradlew.bat assembleFossRelease assembleGplayRelease` | BUILD SUCCESSFUL 5m 11s, 91/91 tasks |

Release APKs (unsigned by default — no signing config is configured, same as
upstream). Sign with `.\scripts\sign-release.ps1` before installing; the signed
files were verified with `apksigner` (v2 + v3) and installed successfully on an
API 36 emulator:

- `app\build\outputs\apk\foss\release\phone-22-foss-release-unsigned.apk` (8.2 MB)
- `app\build\outputs\apk\gplay\release\phone-22-gplay-release-unsigned.apk` (8.2 MB)

## Screenshots

- `docs/screenshots/keypad/light.png` — keypad, light
- `docs/screenshots/keypad/dark.png` — keypad, dark
- `docs/screenshots/keypad/font200.png` — keypad, dark + 200% font scale (no clipping)
- `docs/screenshots/keypad/main.png` — main tabs, light
- `docs/screenshots/keypad/settings.png` — settings, light

True-black and tablet captures still required. The debug gallery compiled but
could not be screenshotted via `am start` because it is intentionally not
exported; no blank capture is kept.

## Known verification workaround

Commons shows an "fake version" dialog for any fork that is not signed with
Fossify's official key. In **debug builds only**, `SplashActivity` and
`DialpadActivity` bypass it so the UI can be inspected. **Release builds keep
the upstream warning.** This does not alter telephony behaviour.

## Manual checklist (to complete before sign-off)

- [ ] Default dialer role request
- [ ] Incoming call / outgoing call
- [ ] Hold / mute / speaker / audio route
- [ ] Dual SIM selection
- [ ] Call log and recents filtering
- [ ] Blocking (blocked numbers)
- [ ] Backup export / import
- [ ] Orientation change and tablet/foldable widths
- [ ] Dark mode / true-black dark
- [ ] TalkBack and 200% font scale
- [x] Manifest permission diff vs upstream is empty — 20 `<uses-permission>`
      lines in both `main` at `eb1d3859` and current `main`; `Compare-Object`
      returned no differences (2026-11-29).
- [x] Release APKs build (both flavors, unsigned). Installation of the
      unsigned release APK not attempted; would need a signing config.
