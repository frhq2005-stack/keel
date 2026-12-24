# ADR 0003: foreground watcher spike (Usage access + overlay)

Status: accepted for the spike. **Not yet measured on a phone.**

Why: T-006 needs to know whether a 1 s UsageStats poll plus a `TYPE_APPLICATION_OVERLAY`
window is fast and cheap enough before block rules are built on it.

What the spike does:
- `:enforce` runs a `specialUse` foreground service (Android 14+ type) with a low
  importance notification, a Stop action and a Go home button on the overlay.
- It reads `ACTIVITY_RESUMED` events through `UsageStatsManager`. On Android 15+ it uses
  the filtered `UsageEventsQuery`; on older versions the legacy `queryEvents` call.
- It polls every 1 s **only while the screen is on**; screen off cancels the loop.
- One hard-coded package (`com.instagram.android`, `BlockedApps.demo`) is covered by a
  full-screen overlay. Leaving that app hides the overlay.

Expected, not measured:
- Detection delay: 0 to 1 s after the system records the resume, plus overlay draw time.
- Battery: one UsageStats query per second while the screen is on. Expected small but
  this is exactly what must be measured, not assumed.

Android version notes (from the official docs, not measured):
- Android 10+: background activity starts are restricted, so an overlay (not an activity)
  is the blocking surface. Android 17 further hardens background activity launch.
- Android 13+: `POST_NOTIFICATIONS` is a runtime permission. If denied, the service still
  runs but its notification is only visible in the Task Manager.
- Android 14+: every foreground service needs a type; this one declares `specialUse` with
  `FOREGROUND_SERVICE_SPECIAL_USE`.
- Android 15+: the filtered `UsageEventsQuery` is available and used; older versions fall
  back to the legacy query.
- OEM battery managers (Xiaomi, Samsung, ...) may still kill the service; the battery
  exemption card is the mitigation to test.

Result: **blocking confirmed on a phone** (Oppo F15, ColorOS, Android 11) after the
overlay was moved to the main thread (T-019); before that it silently failed because
WindowManager needs a Looper. Detection delay, battery and overnight survival are still
**not measured**. A human must run the steps below and fill those in.

Real phone test steps:
1. Install the APK, open Keel > Focus, grant Usage access, Display over other apps,
   Notifications and Battery exemption. Start watching; the notification appears.
2. Open `com.instagram.android` (change `BlockedApps.demo` and rebuild if it is not
   installed). Count seconds until the overlay covers it.
3. Tap Go home. The overlay should disappear within about a second. Open the app again,
   press Home while the overlay is up, check the same.
4. With the overlay up, try Back, Home, Recents and a notification tap. Write down what
   escapes and what does not.
5. Lock the phone 5 to 10 minutes. Note battery % before and after (Settings > Battery)
   and whether blocking still works on unlock.
6. Reboot. This spike has no boot receiver, so the watcher is expected to be off; confirm
   that the notification is gone and nothing pretends to watch.
7. Report: detection delay, battery drop, whether the service survived, Android version
   and OEM. Then this ADR can say what is true.

If the delay or battery is bad: try 2 s polling, then a `queryEvents` window instead of
polling, before changing the architecture. If the overlay is unreliable: keep it, add a
fallback full-screen activity for the cases Android allows.
