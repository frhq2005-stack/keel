# Design: "Instrument"

The app feels like a small, well made device: physical controls, one big readout, quiet
surfaces, one orange. This replaces the earlier "Calm pressure" spec.
`docs/design/reference.html` shows the direction. `docs/design/refs/` holds screenshots of
another app (blockit): match the quality and feel only. Never copy its logo, name, glyphs,
artwork or exact screens.

## Tokens
| token | light | dark |
|---|---|---|
| bg | #E6E5E2 | #000000 |
| tile | #FFFFFF | #221B18 |
| well (tracks, unselected) | #DAD9D6 | #171210 |
| ink | #3F3835 | #F3EDE9 |
| inkMuted | #625C58 | #ADA19A |
| accent | #E8531F | #FF7A42 |
Light accent on white is only about 3.6:1: use it for shapes and large marks, never small text.
Accent means "now": today, the current value, the one active thing. Nothing else.
Dynamic color is off by default. Other accent presets may replace only `accent`.

## Type
- Readouts (time, streak, counts): our own blocky digits drawn on Canvas from a 3x5 or
  5x7 grid. No pixel font for sentences.
- Everything else: one clean sans (Figtree). Sentence case. 16 body, 14 label, 22 title.

## Layout
- Bento tiles, 8 dp gaps, 16 dp margins. Radius 24 tiles, 16 small, full for pills.
- Each screen: top pills, ONE readout tile, controls below, floating pill nav.
- Controls sit in the lower two thirds, within thumb reach.
- Depth by tone only. No drop shadows, gradients or blur.

## Tactile components (:core:design)
| component | behaviour | haptic |
|---|---|---|
| Key | press: scale 0.96, tone darkens, springs back | KEYBOARD_TAP |
| Dial / ridged wheel | drag, snaps to detents, small fling | CLOCK_TICK per detent |
| Segmented switch | selected block slides between cells | CLOCK_TICK |
| Slide to confirm | thumb follows finger, springs back under 90% | CONFIRM at end |
| Toggle | square thumb travels, snaps | KEYBOARD_TAP |
| Readout | changed digits roll | none |
Use `view.performHapticFeedback` (CONFIRM needs API 30; fall back to LONG_PRESS).
Haptics have a setting. Sounds are optional and off by default.
Every drag control also has tap buttons and TalkBack actions. Targets at least 48 dp.

## Consistency chart (GitHub style, ours)
- Grid: weeks are columns, 7 rows, square cells with 3 dp gap, inside a tile. Scrolls
  sideways, opens at today.
- 5 levels from `well` to `ink` by share of due habits done. Today has an accent ring.
- Days with nothing due look different from missed days (small centre dot).
- Tap or drag across cells: tick haptic, readout below shows "Wednesday 17, 3 of 4".
- Month labels on top. Day, month, year switch beside it. Draw on one Canvas.
- TalkBack: a text summary plus previous and next day actions.
Draw it ourselves. kizitonwose/Calendar (MIT) has HeatMapCalendar if that proves hard.

## Screens
- Today: readout "2/4", habit keys, earned minutes
- Focus: time readout, preset blocks, ridged wheel, slide to start
- Active block: black, countdown, ends-at, emergency pass and phone ALWAYS visible
- Progress: chart, readout, range switch
- You: toggle rows, theme as three keys
- Nav order: Today, Focus, Progress, You

## Motion and performance
Springs for anything touched. Under 300 ms for state changes. Animate with graphicsLayer
or draw scope, so no recomposition per frame. Respect "remove animations".

## Done means
Light, dark, font 200%, TalkBack, Roborazzi screenshot viewed, haptics checked on a phone.

## Ideas to study (check LICENSE before copying any code)
- github.com/dim971/rareui-android: rolling odometer digits (listed as MIT)
- github.com/HapeLee/mochi-compose: springy controls, haptics, a "Nothing" style
- github.com/asmodeus-oos/NI-Dialer: dot matrix readout, tactile light and dark themes
- Search terms for the human on Pinterest or Mobbin: "Teenage Engineering UI",
  "Nothing OS widgets", "Braun Dieter Rams interface", "bento habit tracker"

## The prototype is the screen spec
`docs/design/reference.html` shows layout and behaviour for Today, Focus, Active block,
Progress, You, New habit and Log a slip. Its data is fake. Glyph icons are placeholders:
use Material Symbols. Do not port the HTML. Rebuild each screen natively and compare
screenshots.
