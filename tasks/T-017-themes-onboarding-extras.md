---
id: T-017
title: Themes, onboarding, extras
status: done
tier: any
deps: [T-008, T-002a]
locks: [manifest]
build: yes
---
## Read
docs/PRODUCT.md M8; DESIGN.md

## Do
Onboarding under 2 minutes: welcome, pick one habit (template or type a name), pick one
app, grant usage access + overlay (notifications and battery optional), then create the
habit and the first block group and start watching. Shown only until the first run
completes (`OnboardingStore`).
The rest is split out: T-017a (accents, icon choice), T-017b (import/export),
T-017c (app lock).

## Done when
Fresh install to first blocked app in under 2 minutes.

## Plan

## Result
Done: onboarding under 2 minutes.
- Split: T-017a (accents, icon choice, density), T-017b (import/export), T-017c (app lock). T-017 keeps only onboarding.
- Flow: welcome -> one habit (4 templates or type a name) -> one app (launcher apps, radio list) -> permissions (usage access and overlay required, notifications optional, battery stays in Focus) -> ready. Five step dots, Back on every step after the first.
- `KeelRoot` shows onboarding only until `OnboardingStore` has the first-run flag; then the four-tab shell. Finishing writes `Created` + `BlockGroupSaved` (unlock = that one habit, target = the chosen app) through `OnboardingViewModel`, starts the watcher and marks onboarding done.
- Shared permission UI moved to `ui/permissions` and reused by Focus.
- Tests: `OnboardingViewModelTest` (saves the habit and the group with `UnlockRule.One`, rejects blank choices) and the reworked `KeelNavTest` (renders the real shell with a real container, still covers add, tick, undo and the Focus tab). `./scripts/verify.sh` -> `OK  APK: dist/keel-cdb59c4.apk`.
- Not done: no Roborazzi screenshot for the onboarding steps, no full UI walk of onboarding in a test, and the "under 2 minutes" claim needs a human on a phone.
- Not tested on a device.
