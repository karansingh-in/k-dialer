# QA gate — Dialer

## Phase status

- [x] Phase 0 recon: `docs/RECON.md`, baseline `BUILD SUCCESSFUL in 2m 10s`
- [x] Phase 1 design system: tokens, Inter, true-black theme, rebrand
- [ ] Phase 2 component library: token-backed drawables/styles + `IosUi` helpers
- [ ] Phase 3 screens: keypad and main restyled; others pending
- [ ] Phase 4 QA: release build, manifest diff, tests, manual checklist

## Build proof

| Command | Result |
|---|---|
| `.\gradlew.bat assembleFossDebug` (unmodified baseline) | BUILD SUCCESSFUL 2m 10s |
| `.\gradlew.bat assembleFossDebug` (Phase 1) | BUILD SUCCESSFUL 14s |
| `.\gradlew.bat assembleFossDebug` (keypad pass) | BUILD SUCCESSFUL 16s |

## Screenshots

`docs/screenshots/keypad/light.png` — keypad in light mode.
`docs/screenshots/keypad/main.png` — main tabs in light mode.
Dark, true-black and 200%-scale captures still required.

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
- [ ] Release APK builds and installs
