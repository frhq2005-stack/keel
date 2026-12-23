---
id: T-002a
title: Instrument restyle of the design system
status: todo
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
