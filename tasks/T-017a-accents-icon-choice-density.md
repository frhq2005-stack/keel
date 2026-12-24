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
Done: accents, bundled icon choice, accent-aware overlay.
- Accent tokens live once in `:core:domain/AccentTokens.kt` (pure Kotlin ARGB ints plus the
  shared preference keys); `:core:design` maps them to Compose `Color` and `:enforce` reads
  them for the block overlay, so changing the accent repaints the UI and the overlay.
- You tab now has a real Appearance card: six named accent chips with color swatches and three
  launcher icon variants, persisted via `AppearanceStore` and fed to `KeelTheme` in `KeelRoot`.
  Devices and Partner remain honest placeholders.
- Launcher icon switching uses three `activity-alias` entries with distinct vector icons;
  `applyIcon` enables the chosen alias before disabling the others so a launcher entry is never lost.
- Density control left out on purpose: there is no honest per-screen density API without
  duplicating M3 window sizing; faking it with font scale would break the type scale.
- Tests: `AppearanceStoreTest`, `AppIconSwitchTest`, `BlockOverlayAccentTest`, plus 12 accent
  screenshots (6 accents x light/dark) and You light/dark/200%, recorded and inspected.
  `./scripts/verify.sh` -> `OK  APK: dist/keel-a7ad129.apk`.
- Not tested on a device: accent persistence across a restart and launcher icon refresh.
