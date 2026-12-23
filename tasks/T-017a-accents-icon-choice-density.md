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

## Result
