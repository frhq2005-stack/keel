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
1. WatchStatus: last foreground package, last verdict, last poll time, poll count, last error.
2. Service: exception-proof poll loop and overlay add/remove, Logcat tag KeelWatch, 10 min start look-back, publish each poll.
3. Focus watcher card: show the diagnostics in plain words so detection, decision and overlay failures are distinguishable.
4. Pure diagnostic summary with a unit test; keep the service start/stop test green.
5. Re-record the Focus screenshot, run verify, hand the APK to the human with what to report.

## Result
