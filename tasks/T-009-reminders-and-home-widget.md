---
id: T-009
title: Reminders and home widget
status: todo
tier: any
deps: [T-005, T-002a]
locks: [manifest, gradle]
build: yes
---
## Read
docs/PRODUCT.md H5, D1

## Do
Notifications with Done and Snooze. One Glance widget for today.

## Done when
Tick from notification and widget updates the app.

## Plan

## Result
Done: reminders with actions and a Glance home widget.
- Reminder: opt-in card on Focus (toggle + time chips). One alarm via `AlarmManager.setAndAllowWhileIdle` (no exact-alarm permission needed); it posts one habit at a time, the first due habit not done, with the count left. Actions: Done (appends `Ticked` through the event log, then posts the next habit) and Snooze (15 min). Re-armed on boot and on app start; a missed alarm is a few minutes late by design, never exact.
- Widget: Glance 1.2.0 `KeelWidget` (3x2), today's due habits, each checkbox writes the same `Ticked`/`Unticked` event and refreshes the widget. Empty state says "Nothing due today." Updates on action plus a 30 min period.
- Tests: `nextReminderMillis` (later today, tomorrow, exactly now, invalid hour), `reminderPlan` (first open habit, rest day, all done), `widgetHabits` (order, done flag, limit, empty). Focus screenshot re-recorded after the new card and looked at. `./scripts/verify.sh` -> `OK  APK: dist/keel-645be77.apk`.
- Not done: widget refresh when the app (not the widget) changes the log waits for the 30 min period; reminder Done handles one habit; snooze is fixed at 15 minutes; no per-habit reminder times.
- Not tested on a device (none reachable): the notification, its actions, the widget on a launcher and boot re-arm all need a human phone test.
