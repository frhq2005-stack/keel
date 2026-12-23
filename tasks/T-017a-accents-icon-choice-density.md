---
id: T-017a
title: Accents, icon choice and density
status: todo
tier: any
deps: [T-008, T-002a]
locks: [manifest]
build: yes
---
## Read
docs/DESIGN.md (Tokens), docs/PRODUCT.md D2

## Do
A You-tab appearance section: accent presets (only `accent` changes, per DESIGN), app icon
choice among bundled variants, and layout density if it stays honest. Persist the choice
and feed it to `KeelTheme` everywhere, including the block overlay colors.

## Done when
Changing the accent repaints every screen and survives a restart; a screenshot per accent
in light and dark is recorded and looked at.

## Plan
1. Appearance model + store (accent, icon variant) in the app; KeelRoot owns it and feeds KeelTheme.
2. You tab: real Appearance card (named accent chips, icon chips), honest placeholders for devices/partner.
3. Launcher icon switching with three activity-alias entries: enable the chosen one first, then disable the others.
4. Screenshots: AppearanceCard for all 6 accents in light and dark, plus You light/dark/200%, looked at.
5. Tests: store round trip and fallback, icon alias switching; verify. Density is not faked (see Result).

## Result
