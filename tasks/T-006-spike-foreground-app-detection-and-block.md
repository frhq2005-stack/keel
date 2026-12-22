---
id: T-006
title: SPIKE: foreground app detection and block screen
status: done
tier: any
deps: [T-001]
locks: [gradle, manifest]
build: yes
---
## Read
docs/PLATFORM.md

## Do
Create :enforce. Usage access + overlay permission flow, foreground service, hard-code one blocked package. Report delay, battery behaviour, and Android version differences.

## Done when
Real phone test steps written; ADR with measured result or 'not yet measured'.

## Plan
1. Create :enforce (gradle + manifest): usage access, overlay, specialUse FGS, notification, battery exemption.
2. Watcher: ACTIVITY_RESUMED via UsageStatsManager (filtered query on 35+, legacy below); pure overlay decision.
3. BlockWatchService: 1 s poll only while the screen is on; cover one hard-coded package; Go home + Stop actions.
4. Focus tab in app: live permission cards, start/stop, status; honest about what is not measured.
5. Unit tests for the pure decision/event code, ADR 0003 with measured-or-not results, phone test steps, verify.

## Result
Done: :enforce spike with Usage access + overlay.
- `:enforce` module: `BlockWatchService` (foreground service, `specialUse` type on 14+), 1 s foreground poll only while the screen is on, `ForegroundAppReader` (ACTIVITY_RESUMED; filtered `UsageEventsQuery` on 15+, legacy query below), `BlockOverlay` (TYPE_APPLICATION_OVERLAY, Go home button), one hard-coded package (`BlockedApps.demo = com.instagram.android`), Stop action in the notification.
- Pure logic with tests: `decideOverlay()` (show/hide/leave alone) and `latestForeground()`; a Robolectric test starts and stops the service. Focus tab in the app now has the real permission cards (usage, overlay, notifications, battery), start/stop and in-process status; Focus screenshots (light, dark, 200% font) were recorded and looked at.
- ADR: `docs/memory/adr/0003-foreground-watcher-spike.md`.
- Measured: **nothing on a phone yet.** Delay is expected to be 0-1 s plus overlay draw; battery is unmeasured. No phone or emulator is reachable from this shell. All phone numbers below must be filled by the human.
- Not done: rules from habits (T-007), boot restart, several blocked apps, styled block screen, status across process death. The overlay is plain Views with a few raw dp values; the branded screen comes later.
- `./scripts/verify.sh` passes (all tests, assembleDebug, lint). APK: `dist/keel-59aa279.apk`.
- Phone steps (full list in ADR 0003): install, Focus tab, grant all four permissions, Start watching, open Instagram, count seconds to the overlay, press Go home, lock the phone 5-10 min and note battery %, reboot and confirm the watcher is honestly off. Report delay, battery and Android version.
