---
id: T-003
title: Habit domain: schedules and streaks
status: todo
tier: any
deps: [T-001]
locks: []
build: yes
---
## Read
docs/PRODUCT.md M1

## Do
Pure types: Habit, HabitKind, Schedule, Event, fold to State, isDue, streak, strength. Dates passed in. Define how freeze, vacation and N-per-week affect a streak, in KDoc.

## Done when
Table tests including timezone change, DST, month and year ends, undo, back-fill.

## Plan

## Result
Now works (`:core:domain`, pure Kotlin, no Android imports):
- Types: `HabitId`, `Habit`, `HabitKind` (Check, Amount, Timer, Checklist, Avoid), `Schedule` (Daily, Weekdays, PerWeek, EveryNDays), `HabitEvent` (Created, Ticked, Unticked, Slipped, Froze, Vacation), `HabitState` + `fold`.
- Functions: `isDue`, `currentStreak`, `bestStreak`, `strength`, `weekOf`.
- KDoc defines freeze (keeps streak, adds no day), vacation (skipped), N-per-week (weeks count; current week pends; a fully vacation week is neutral), back-fill (counts like a normal tick) and undo (Unticked).
- Tests are table-style: `ScheduleTest` (daily, weekdays, quota + ISO week, every N across month/year ends, timezone change, DST 23-hour day), `StreakTest` (pending today, a miss breaks current but not best, freeze, vacation, per-week, back-fill + undo, strength decay), `FoldTest` (each event + list fold equals fold one by one), `HabitTest` (value class, invariants).
- `./gradlew :core:domain:test` -> BUILD SUCCESSFUL.
- `./scripts/verify.sh` -> `OK  APK: dist/keel-b014b2c.apk` (exit 0).

Not tested on a device: this is domain code only, no UI yet.
