---
id: T-005
title: Today screen and add habit
status: done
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
Done: Today screen and add habit.
- Shell: Navigation 3 1.2.2 with four tabs (Today, Focus, Progress, You). Only Today is real; the other three are honest placeholder screens. Tab switch keeps Today at the root of the back stack; back exits from Today.
- Today: progress ring + "N habits to unlock", habit rows (schedule label, streak, check), empty state, undo snackbar, FAB and a bottom-sheet add form with templates (2 taps to add).
- Logic: `TodayViewModel` turns taps into `Created` / `Ticked` / `Unticked` events and folds the log back into `TodayUiState`; no business logic in composables. `EventMetaFactory` makes ids and a local monotonic HLC (real HLC with device tiebreak comes with sync, T-013). `AppContainer` wires Room + repository; the database file survives restarts.
- Tests: `./scripts/verify.sh` passes (all modules, assembleDebug, lint). New: `TodayUiStateTest`, `EventMetaFactoryTest`, `TodayViewModelTest` (add, tick, undo, reopen over the same DB), `KeelNavTest` (real MainActivity: add via sheet, tick, undo, switch tab), `TodayScreenshotTest` (empty light, full light, full dark, full at 200% font). I looked at the four PNGs; the dark theme needed a theme-level Surface fix, now correct.
- Not done: no delete-habit event; the Nav back stack is not saved across process death yet; no separate loading/error state (the local fold has no failure channel); blocking is not part of this card.
- Not tested on a device (none reachable here).
- APK: `dist/keel-<hash>.apk` after verify.
- Phone steps: install the APK, open Keel, tap + (or "Add a habit"), pick a template or type a name, Add. Tick the circle. Swipe/kill the app from recents, reopen: the habit and its tick are still there. Tap a ticked circle or Undo in the snackbar to untick.
