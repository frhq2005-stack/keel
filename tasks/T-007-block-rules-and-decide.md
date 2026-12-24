---
id: T-007
title: Block rules and decide()
status: done
tier: any
deps: [T-003]
locks: []
build: yes
---
## Read
docs/PRODUCT.md M2; PLATFORM.md failure behaviour

## Do
Pure BlockRule, unlock rule, schedule, earned minutes, essentials allow-list, decide(rules, progress, now, app): Verdict.

## Done when
Exhaustive tests. Essentials can never return Block.

## Plan

## Result
Done: pure block rules and `decide()` in `:core:domain`.
- `BlockRule.kt`: `BlockTarget.App/Website`, `BlockSchedule.Always/Days/Window` (a window crossing midnight belongs to its start day), `UnlockRule.All/AnyOf/One` with `isSatisfied`/`habitsLeft`, `BlockGroup` with validated invariants and kotlinx serialization (new `LocalTimeSerializer`).
- `Decide.kt`: `DayProgress` (done habits, banked and spent minutes), `DecideContext` (now, progress, self package, essentials), `Verdict.Allow(ESSENTIAL | NOT_SCHEDULED | UNLOCKED | EARNED_MINUTES)` or `Verdict.Block(groupId, habitsLeft)`. Order: essentials first, then active groups, then unlock, then banked minutes, then block the closest group.
- `Essentials.known` is the floor (Settings, system UI, telecom, dialer, incall UI, `android`); Keel itself and the platform-resolved essentials set are always allowed.
- Tests: window boundaries and overnight windows, rejected invalid windows/rules/groups, JSON round trip, and decide cases: no group, inactive schedule, unlocked, unmet, several groups (any unmet blocks, closest is reported), banked vs spent minutes, every essential never blocked, essentials do not apply to websites, unrelated target. `./scripts/verify.sh` passes.
- Not done: groups are not stored yet (needs an event variant), `decide()` is not wired into the watcher yet (T-008), the real launcher/IME/dialer essentials must be resolved on the device, no strictness or earned-time spending UI.
- APK: `dist/keel-f9bff9c.apk`.
