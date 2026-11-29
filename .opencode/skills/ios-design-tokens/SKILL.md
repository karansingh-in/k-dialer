---
name: iOS Design Tokens
description: Token and typography reference for the Dialer iOS-inspired redesign. Use before writing or reviewing any UI code, layout, color, or spacing in this repo.
---

# iOS Design Tokens

The single source of truth is `docs/DESIGN.md`. Always read it before making
a UI decision; if it disagrees with this summary, `docs/DESIGN.md` wins.

## Rules

- Never hardcode a color, text size, corner radius, or spacing value in a
  layout or drawable. Reference a token resource instead.
- Typography is the named Inter scale (Large Title 34, Title 1 28, Title 2 22,
  Title 3 20, Headline 17 semibold, Body 17, Callout 16, Subhead 15,
  Footnote 13, Caption 12/11) with tight tracking on sizes >= 20.
- Spacing is a 4dp grid; standard margins are 16dp; touch targets are >= 44dp.
- Colors are semantic (label / secondaryLabel / tertiaryLabel / separator /
  systemBackground / secondarySystemBackground / groupedBackground / fill)
  with complete light, dark, and true-black dark values.
- Material You dynamic color is opt-in only, never the default.
- Icons are Phosphor/Lucide vector drawables at a consistent optical size and
  stroke weight. No SF Pro, SF Symbols, or Apple assets.

## Checklist

1. Read `docs/DESIGN.md`.
2. Identify the named token for every visual value you are about to write.
3. If a token is missing, add it to `docs/DESIGN.md` first, then use it.
4. Verify light, dark, true-black, and 200% font scale.
