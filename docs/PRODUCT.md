# Product

Working name: Keel (change freely). One sentence: **your apps open after your habits are done.**

## Principles
1. The core loop is sacred: see today, do habit, tick, apps unlock. Under 2 taps.
2. Strict when the user asked for it, never a trap. Consent is explicit.
3. Honest: the UI states what it can and cannot block.
4. Private: local-first, works offline, no ads, no tracking.

## Features (M = build order)
### M1 Habits
- H1 Types: check, amount (unit + goal), timer, checklist, avoid (log slips)
- H2 Schedules: daily, weekdays, N per week, every N days
- H3 Streak (current, best) plus a "strength" score that decays gently, so one miss
  does not erase months. Freeze days and vacation mode.
- H4 "Minimum version" per habit (1 page instead of 20): keeps the streak, counts partial
- H5 Today screen, history heatmap, per-habit stats, day notes, reminders with actions
- H6 Undo for every tick. Past days editable, marked as back-filled.

### M2 Earn your apps
- B1 Block groups: apps + websites + schedule
- B2 Unlock rule: all habits / any N of these / specific habit
- B3 Earned time bank (finish habit, get X minutes; spend when you choose)
- B4 Block screen: shows what is left, one tap to do it. Calm, not insulting.
- B5 Daily limits and open-count limits per app
- B6 Friction ladder instead of only a wall: wait 15 s, type a reason, then block

### M3 Strictness (user picks one per block group)
- S1 Soft: dismissible after a delay
- S2 Firm: loosening any rule waits 1 to 72 h; tightening is instant
- S3 Locked: S2 plus uninstall protection (device admin). Opt-in with plain warning
- S4 Emergency pass: limited per month, logged, always exists

### M4 Destructive habits and consequences
- C1 Triggers: self-reported slip, limit exceeded, repeated open attempts
- C2 Consequences (chosen by the user in advance): extra habit required, longer lock,
  cooldown, lost earned minutes, streak reset, partner notified
- C3 Bounds: max 24 h, never essentials, no food or exercise punishments, no shaming text
- C4 Slip journal: time, trigger, mood (optional). Weekly pattern view.

### M5 Sync (docs/SYNC.md)
- Y1 Pair devices by QR. Ticks, habits and block rules converge on all devices.

### M6 Adult content filter
- A1 Local VPN that filters DNS for all apps and browsers, plus family-filter upstream
- A2 Block known DoH bypass hosts; show status honestly when the filter is off

### M7 Accountability
- V1 Morning commitment, evening review, daily focus score (idea from Vowbind)
- V2 Partner: sees only what you share; can approve an early unlock
- V3 Proof: photo, QR code or NFC tag, Health Connect steps/workout/sleep

### M8 Delight and extras
- D1 Home widgets, quick settings tile
- D2 Themes, accent, icon packs, layout density
- D3 Short-video feed blocking and counter (needs accessibility; optional, see PLATFORM)
- D4 Implementation intentions ("after coffee, I read")
- D5 Import CSV / Loop; export everything; app lock
- D6 Weekly review: what worked, one suggested adjustment (rules, not AI, at first)

## Not now
Money stakes, public leaderboards, iOS, LLM coach, Play Store release.
