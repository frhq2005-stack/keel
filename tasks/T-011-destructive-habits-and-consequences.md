---
id: T-011
title: Destructive habits and consequences
status: todo
tier: any
deps: [T-008, T-002a]
locks: [db-schema]
build: yes
---
## Read
docs/PRODUCT.md M4

## Do
Avoid habits, triggers, user-chosen consequences with bounds, slip journal.

## Done when
Bounds enforced in domain tests; consent screen.

## Plan

## Result
Done: destructive habits and consequences.
- Domain `Consequence.kt`: trigger kinds (slip, limit, repeated opens); consequences (extra habit, longer lock, cooldown, lost earned minutes, streak reset, partner); at most 3 per rule, one rule per trigger; `apply()` clamps total lock + cooldown to 24 h, lost minutes to what was earned and to 24 h, and keeps habits/resets distinct.
- Slip journal `SlipJournal.kt`: `SlipRecord` (habit, date, minute, trigger, optional mood), hour bands, `WeeklyPattern` (counts by trigger and band, most common trigger, night slips). New events `SlipLogged` and `ConsequencePlanSaved` fold into `HabitState.slipJournal` (sorted) and `consequencePlan`; the old `Slipped` event still works.
- UI: "Log a slip" sheet on Today (habit, what set it off, optional mood, this week's count shown back without judgement). Consequences card on Focus with a consent sheet: the bounds are spelled out (24 h, never phone/Settings/launcher/keyboard, no food or exercise, no shaming) and one consequence is chosen in advance.
- Tests: `ConsequenceTest` (constructor bounds, delay cap, lost-minute cap, distinct lists, invalid plans, JSON round trip) and `SlipJournalTest` (band boundaries, weekly counts, fold order, JSON). Full `./scripts/verify.sh` passes: `OK  APK: dist/keel-354315b.apk`. Focus and Today screenshots re-recorded and looked at.
- Not done: the plan is stored and bounded but not yet applied at runtime by the watcher (that belongs with strictness, T-010); the weekly pattern is one summary line, not the full pattern view; no per-trigger plans in the UI.
- Not tested on a device.
