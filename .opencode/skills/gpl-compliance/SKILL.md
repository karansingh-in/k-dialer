---
name: GPL Compliance
description: License, attribution, and rebrand checklist for the Dialer fork of Fossify Phone. Use before committing rebrand, resource, or manifest changes.
---

# GPL Compliance

Upstream is Fossify Phone (GPL-3.0). This fork must stay GPL-3.0.

## Non-negotiables

- Keep `LICENSE` and every existing copyright / SPDX header intact.
- New files copied or adapted from Fossify Commons keep their original GPL
  header and gain a note saying where they came from.
- Keep a NOTICE/README section crediting Fossify Phone as upstream with its
  repository URL and license.
- Do not vendor a whole dependency. Vendor only the specific Commons UI pieces
  that must be restyled, with their headers.
- No new permissions. Diff `app/src/main/AndroidManifest.xml` against the
  upstream baseline; the only allowable changes are the rebrand (app id,
  label, icon) and nothing that adds or removes a `<uses-permission>`.
- No new network access, analytics, ads, or third-party SDKs.
- No SF Pro, SF Symbols, Apple logos, or Fossify logo in new artwork.

## Per-commit checklist

1. `git diff --check` and `git diff --stat` reviewed for unintended files.
2. New source files have the GPL header.
3. Manifest permission list compared to the recorded upstream baseline in
   `docs/RECON.md`.
4. LICENSE untouched; attribution section present.
5. No binary assets added unless they are original vector artwork.
