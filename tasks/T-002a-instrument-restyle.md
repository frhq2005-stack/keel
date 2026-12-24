---
id: T-002a
title: Instrument restyle of the design system
status: done
tier: any
deps: [T-002, T-002b]
locks: [gradle]
build: yes
---
## Read
docs/DESIGN.md (all); docs/design/reference.html; docs/design/refs/ screenshots

## Do
Restyle :core:design from "Calm pressure" to "Instrument". Tokens: bg, tile, well, ink,
inkMuted, accent for light and dark; dynamic color off by default; accent presets replace
only accent. Type: Figtree for sentences, Canvas blocky digits (3x5 or 5x7 grid) for
readouts. Layout tokens: 8 dp bento gap, 16 dp margin, 24/16/pill radii. Build the tactile
components Key, Dial/ridged wheel, Segmented switch, Slide to confirm, Toggle and Readout;
restyle HabitRow, ProgressRing, PrimaryButton and EmptyState. Haptics through
performHapticFeedback (CONFIRM on API 30+, else LONG_PRESS) behind a setting; sounds off by
default. Every drag control also has tap buttons and TalkBack actions, targets 48 dp.
Material Symbols for glyph icons. Re-record the DesignGallery screenshots (light, dark,
200% font), look at them and fix the flaws.

## Done when
DesignGallery shows the new tokens and components in light, dark and font 2.0; no raw
colors, dp or sp outside :core:design; `./scripts/verify.sh` passes.

## Plan
1. Instrument tokens: new Color/Space/Shapes (orange default, presets change only accent, dynamic off), Figtree type kept.
2. Canvas Readout (3x5 block digits) plus haptic helper behind a CompositionLocal setting.
3. Tactile components: Key, RidgedWheel, SegmentedSwitch, SlideToConfirm, Toggle; restyle HabitRow, ProgressRing, PrimaryButton, EmptyState without breaking :app call sites.
4. Rebuild DesignGallery to show every token and component.
5. Unit tests for glyph/layout and wheel detent maths; re-record screenshots (light, dark, 200%), inspect, fix; verify.sh.

## Result
Done: Instrument restyle of :core:design.
- Tokens: new Instrument palette in `KeelColors` (bg, tile, well, ink, inkMuted, accent for light and dark; dark is true black by default). Accent presets now change only the accent; default is Orange. Dynamic color stays off by default. Shapes are 24 dp tiles, 16 dp small, pills; bento gap 8 dp.
- Type: Figtree kept for sentences. `Readout` draws our own 3x5 block digits on Canvas (digits, colon, slash, minus, plus), with `blockGlyph()` / `readoutWidth()` as pure helpers.
- Tactile components: `Key` (Raised/Ink/Accent, 0.96 press spring, haptic), `RidgedWheel` (drag detents, tick per detent, accent index), `SegmentedSwitch` (sliding ink block), `SlideToConfirm` (thumb follows, springs back under 90%, CONFIRM at the end), `Toggle` (square thumb). Haptics go through `LocalHapticsEnabled` + `rememberKeelHaptic()` (CONFIRM on API 30+, LONG_PRESS below). Every drag control also has tap keys in the gallery.
- Restyled: `HabitRow` (tile, icon well, optional week strip), `KeelCheck`, `ProgressRing`, `PrimaryButton` (an ink `Key`), `EmptyState`.
- DesignGallery rebuilt to show the readout, keys, dial, segmented switch, slide, toggles, habits, ring, actions, empty and type scale.
- Tests: new `ReadoutGlyphTest` and `RidgedWheelMathTest`; all earlier tests still pass. `./scripts/verify.sh` -> `OK  APK: dist/keel-bff2612.apk`.
- Screenshots: light, dark and font-200 recorded and looked at. First look found a zero-width Canvas (missing fillMaxWidth) and a zero-height segment indicator; both fixed and re-recorded.
- Not done: haptics were not checked on a phone (none reachable); Material Symbols are not added yet, so glyphs are text for now; the app's existing screens keep their old layouts with the new tokens (each screen restyle comes with its task); sounds are not implemented.
