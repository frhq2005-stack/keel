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
Done: watcher diagnostics and one real blocking bug fixed.
- Root cause found by reading the code: `BlockOverlay.show/hide` (WindowManager) ran on a `Dispatchers.Default` thread. WindowManager needs a thread with a Looper, so the first Block verdict would throw, kill the watch loop, and leave the card saying "Watching" with nothing covered. All overlay work now runs on the main thread.
- The poll loop is exception-proof: one bad poll is logged (Logcat tag `KeelWatch`), reported, and the next poll tries again. Overlay add/remove failures are caught and reported the same way.
- `WatchSnapshot` now exposes running, covered app, permission problem, error, last foreground package, last verdict, last poll time and poll count. Focus shows a plain line from `watchSummary()`: error > permission problem > not running > no checks yet > no app seen > last app/verdict/age/checks.
- Start look-back is 10 minutes instead of 60 seconds, so an app already in front is found.
- Tests: `WatchSummaryTest` (error wins, permission, stopped vs not-yet-polling, detection suspect, normal line with age clamp); service start/stop test updated; Focus screenshot re-recorded and looked at. `./scripts/verify.sh` -> `OK  APK: dist/keel-746a965.apk`.
- Not tested on the device: the human must install and report the Focus line. If it says "Last app: <blocked app> · block ..." but nothing is covered, it is an OEM overlay problem; if the last app is not the blocked one, it is detection; if "s ago" keeps growing, the service is frozen by ColorOS.
