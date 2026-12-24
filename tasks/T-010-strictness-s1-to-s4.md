---
id: T-010
title: Strictness S1 to S4
status: todo
tier: strong
deps: [T-008, T-002a]
locks: [manifest, db-schema]
build: yes
---
## Read
docs/PLATFORM.md (uninstall); PRODUCT.md M3

## Do
Delayed loosening, emergency pass, optional device admin, clock tamper handling.

## Done when
Tests for every bypass in the skill list; exit path always exists.

## Plan
1. Pure domain: S1/S2/S3 strictness per group, loosening queue (1-72 h), S4 emergency pass (2/month, 15 min, logged), soft dismiss (15 s wait, 15 min relief), clock/reboot-safe expiry.
2. Event log additions; move EventMetaFactory/DeviceId to `:core:data` so the watcher can log exits too.
3. Watcher: apply due commits, soft dismiss and emergency pass, S1 countdown + S4 button in the overlay.
4. Device admin S3: opt-in with plain warning, receiver/manifest/xml, explicit deactivation; Focus strictness and pass UI.
5. Tests for every bypass in enforcement-check; screenshots; `verify.sh`, checkpoint, finish.

## Result
Implemented S1-S4 in `:core:domain` (`Strictness.kt`, `BlockRule.kt`, `Decide.kt`, `HabitEvent.kt`, `HabitState.kt`), `:enforce` (`BootClock.kt`, `DeviceAdmin.kt`, `BlockWatchService.kt`, `BlockOverlay.kt`, manifest + `res/xml/device_admin.xml`) and `:app` Focus UI (`StrictnessCard.kt`, `FocusViewModel.kt`, `FocusScreen.kt`, `BlockGroupEditor.kt`).
- S1: 15 s visible countdown, then 15 min soft dismiss; S4: 15 min pass, 2 per calendar month, logged with both clocks, always available on the overlay and Focus.
- S2/S3: loosening waits the chosen 1-72 h; tightening is instant; commit is one atomic event and requires wall + monotonic clocks (plus boot id) to agree, so clock changes and reboot cannot shorten a lock.
- S3: opt-in device admin with plain explanation and explicit deactivation; declares no policies.
- Bypass tests (`StrictnessTest`, `EventCodecTest`, `FocusViewModelTest`, `DeviceAdminTest`, `BlockWatchServiceTest`, `BlockMessageTest`) and `./scripts/verify.sh` pass; `strictness-light.png` / `strictness-dark.png` recorded.
- Not tested on a real phone: device admin activation/exit dialog, overlay countdown/buttons, watcher commit across reboot, ColorOS battery behaviour.
