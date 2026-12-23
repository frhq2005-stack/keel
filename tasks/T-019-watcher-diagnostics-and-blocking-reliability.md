---
id: T-019
title: Watcher diagnostics and blocking reliability
status: todo
tier: any
deps: [T-006, T-008]
locks: []
build: yes
---
## Read
docs/PLATFORM.md (failure behaviour); docs/memory/adr/0003-foreground-watcher-spike.md

## Do
A real phone says "started watching" but no selected app is covered, with the unlocking
habit unticked (Oppo F15, ColorOS, Android 11). Make the watcher explain itself: expose
last foreground package, last verdict, last poll time and poll count, and any error to
the Focus card. Never let one exception kill the watch loop: catch per poll and around
overlay add/remove, report the message, keep going. Log to Logcat under `KeelWatch`. Use a
10 minute look-back when the loop starts. Add a diagnostic summary with a unit test.

## Done when
The Focus card can tell detection failure (last app not the blocked one), decision
failure (verdict says Allow and why) and overlay failure (verdict Block but no cover)
apart on a real phone; a thrown overlay error no longer stops the loop.

## Plan

## Result
