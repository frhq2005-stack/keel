---
id: T-006
title: SPIKE: foreground app detection and block screen
status: todo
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
