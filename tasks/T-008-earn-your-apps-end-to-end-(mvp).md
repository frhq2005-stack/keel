---
id: T-008
title: Earn your apps: end to end (MVP)
status: done
tier: any
deps: [T-005, T-006, T-007, T-002a]
locks: [manifest, db-schema]
build: yes
---
## Read
docs/PRODUCT.md M2; skill enforcement-check

## Do
App picker, block group editor, real block screen with remaining habits, permission health card, restore after reboot.

## Done when
Pick an app, it blocks, finish habit, it opens. Survives reboot (human test).

## Plan

## Result
Done: earn your apps, end to end (MVP).
- Stored rules: new `BlockGroupSaved` / `BlockGroupRemoved` events fold into `HabitState.blockGroups` (no DB schema change; old logs still decode).
- Enforcement: `:enforce` reads the same Room log through the new `DatabaseProvider` singleton, resolves this device's essentials (launcher, dialer, IME, Settings floor, Keel itself), and runs `decide()` every second. The overlay now says how many habits are left and their names ("2 habits left: Read, Walk"), with a Go home button.
- Honesty: when usage access or overlay permission is lost, the service keeps running but reports the problem to the Focus card ("Blocking is off"); it never pretends to block.
- Reboot: `BootReceiver` restarts the watcher after boot only if the user left it on (persisted flag).
- UI: Focus now has real app picker (launcher apps, search, checkboxes), block group editor (name, apps, unlock rule All/Any N/One, active days), group list with Remove, permission cards and watcher status.
- Tests: domain fold of block groups; pure `blockMessage`; essentials floor on the device; Focus ViewModel save/remove over Room; existing nav test now opens Focus; Focus screenshots (light, dark, 200% font) recorded and looked at. `./scripts/verify.sh` passes.
- Not done: earned time bank spending (B3), editing an existing group (create/remove only), website targets in the UI, strictness/emergency pass (T-010), saving the nav back stack across process death.
- Not tested on a device: no phone or emulator is reachable here. The reboot restore is code plus a human test.
- APK: `dist/keel-e76fdfa.apk`.
- Phone steps: install, open Focus, grant all four permissions, Start watching. New block group: pick an app, choose a habit, Save. Open the blocked app: the overlay should appear in about a second with the habits left. Tick the habit on Today and open the app again: it should open. Reboot with watching left on and check it comes back. Turn usage access off and check Focus says blocking is off.
