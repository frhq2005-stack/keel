---
id: T-005
title: Today screen and add habit
status: todo
tier: any
deps: [T-002, T-004]
locks: [gradle]
build: yes
---
## Read
docs/PRODUCT.md M1; DESIGN.md (IA, screen done)

## Do
Navigation 3 with four tabs (others are placeholders). Today list, tick, undo, add habit in 3 steps or fewer.

## Done when
Human can add a habit, tick it, kill the app, and still see it.

## Plan
1. Wire data into app: Room DB factory, event id + local HLC, AppContainer, Application.
2. TodayViewModel: fold log into due/done items, progress, streak; add, tick, undo.
3. Navigation 3 shell: four tabs, Today real, other three placeholders.
4. Today UI: ring + unlock line, habit rows, empty state, add-habit sheet (2 taps).
5. Unit tests for the pure Today model and HLC ordering; verify.sh, APK for phone.

## Result
