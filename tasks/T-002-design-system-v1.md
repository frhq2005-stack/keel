---
id: T-002
title: Design system v1
status: done
tier: any
deps: [T-001]
locks: [gradle]
build: yes
---
## Read
docs/DESIGN.md (tokens, type, shape, motion)

## Do
Create :core:design: color schemes light, dark, black; type; spacing; shapes; motion. Components: HabitRow, ProgressRing, PrimaryButton, EmptyState. Add Roborazzi.

## Done when
Screenshots for light, dark and font 2.0. No raw values outside :core:design.

## Plan
1. Create :core:design: color (light/dark/black, 6 accents, dynamic), Figtree type, spacing, shapes, motion.
2. Add HabitRow, ProgressRing, PrimaryButton, EmptyState and a DesignGallery.
3. Migrate :app to the design system and delete its local tokens.
4. Run verify, then check no raw colors/sizes leaked into features.
Screenshot harness is split into T-002b (Roborazzi needs its own setup).

## Result
Now works:
- New `:core:design` module: light, dark and true-black color schemes, 6 accent presets (`KeelAccent`), Material You dynamic color on API 31+, Figtree type scale (OFL font + licence bundled), spacing (`KeelSpace`), shapes and motion tokens (`KeelMotion`).
- Components: `HabitRow` (48 dp accessible checkbox, streak number), `ProgressRing` (animated, progress semantics), `PrimaryButton`, `EmptyState`, plus `DesignGallery` showing everything.
- `:app` migrated to `KeelTheme`; its own theme/token files deleted. `grep` finds no raw colors, dp or sp in `app/src`.
- `./scripts/verify.sh` -> `OK  APK: dist/keel-435eb4d.apk` (tests + assembleDebug + lintDebug, exit 0).

Not done: Roborazzi screenshots (light, dark, font 2.0) are split into T-002b, because the screenshot harness needs Robolectric + Roborazzi setup of its own. Nothing was tested on a device.
