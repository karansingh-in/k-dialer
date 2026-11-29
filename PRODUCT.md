# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Primary users are Android phone users who want the familiar shape and cadence
of the iOS Phone app without leaving Android or giving up Fossify Phone's
features. They make and receive everyday calls, manage contacts and recents,
use speed dial and dual SIM, and sometimes use blocking and backup.
[Inferred from the brief; not separately interviewed.]

## Product Purpose

A fully local, privacy-respecting dialer: the complete Fossify Phone feature
set, presented in an iOS-inspired visual language. Success means no lost
function, no new permissions or network access, and a UI that feels native and
responsive on phones and tablets.

## Positioning

The only dialer here that keeps Fossify's GPL-3.0, ad-free, offline behaviour
while adopting iOS's typographic scale, grouped-list structure, and interaction
rhythm — using only permissively licensed type (Inter) and icons
(Phosphor/Lucide), never Apple assets.

## Operating Context

Default-dialer role, incoming/outgoing calls, lock-screen call UI, dual SIM,
conference calls, call blocking, speed dial, call-log import/export. Used on
phones and tablets/foldables, in light, dark, and true-black dark, with
TalkBack and up to 200% font scale.

## Capabilities and Constraints

- Functionality identical to upstream Fossify Phone 1.11.1; presentation only.
- GPL-3.0; LICENSE and upstream headers preserved; Fossify Phone credited.
- Zero new permissions, zero network access, zero analytics or third-party
  SDKs. Manifest permission set identical to upstream.
- No SF Pro, SF Symbols, Apple assets, Fossify logo, or Material You by default
  (dynamic color is opt-in).
- App name **Dialer** (placeholder), applicationId `com.karansingh.dialer`.
- Kotlin package stays `org.fossify.phone` to avoid a risky rename.
- Visual system is pinned by the brief (iOS-inspired, Inter, Phosphor/Lucide,
  iOS semantic colors), so no concept exploration is needed.

## Brand Commitments

Name: Dialer (placeholder, changeable later). Original launcher artwork — no
Fossify or Apple marks.

## Evidence on Hand

`docs/RECON.md` contains the full screen/component/navigation/Commons inventory
and the upstream permission baseline. No Figma frames were supplied; the
written spec is the source of truth. No automated tests exist upstream.

## Product Principles

1. Presentation changes never alter telephony or data behaviour.
2. Privacy is non-negotiable: no permission, network, or tracking additions.
3. Every upstream feature stays reachable, including non-iOS ones.
4. One token system drives every screen; no ad-hoc visual values.
5. Verify with real builds and emulator screenshots, not assumptions.

## Accessibility & Inclusion

WCAG 4.5:1 contrast, TalkBack labels, 200% font scaling without clipping, RTL,
44dp minimum touch targets, respect "remove animations" and system haptics
settings.
