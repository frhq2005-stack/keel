# Design: "Calm pressure"

Material 3 Expressive as the base, restrained. Calm when you are on track, clear and firm
when you are blocked. Beauty comes from spacing, type, one accent and good motion.
Read https://m3.material.io for component behaviour. Do not invent new patterns.

## Color tokens (contrast checked for text pairs)
| token | light | dark |
|---|---|---|
| bg | #FAF8F4 | #111315 |
| surface | #FFFFFF | #1A1D20 |
| ink | #1B1C1E | #E8E6E1 |
| inkMuted | #5C5F66 | #A9ADB4 |
| primary | #2F6B4F | #8FD3AE |
| onPrimary | #FFFFFF | #0B2A1C |
| ember (streaks) | #A64B12 | #FFB27A |
| danger | #B3261E | #FFB4AB |
Also offer: true black (bg #000000), Material You dynamic color, 6 accent presets.
Never convey state by color alone.

## Type
One family with a licence that allows bundling (Figtree, OFL). Scale: 32/40 display,
22/28 title, 16/24 body, 14/20 label, 12/16 caption. Tabular numbers for counters.
Support font scale to 200%.

## Shape and space
Spacing: 4, 8, 12, 16, 24, 32. Screen padding 16. Radius: 12 small, 20 cards, full pills.
Touch targets at least 48 dp. Flat surfaces; tone for depth, few shadows.

## Motion
Use Material motion scheme springs; define `Motion.fast/standard/expressive` once.
- Tick: fill + checkmark draw, haptic, streak number rolls (under 400 ms)
- All done: one short celebration, then stops
- Navigation: shared axis / container transform, predictive back
- Animate transform and alpha (graphicsLayer), not layout size where avoidable
- Respect "remove animations". No blur, no looping effects, no video on low-end.
- Use stable keys in lazy lists; defer state reads to draw/layout.

## Information architecture
Bottom bar: Today | Focus (blocks) | Progress | You
- Today: progress ring + "2 habits to unlock", habit list, FAB add
- Focus: block groups, strictness, filter status, earned minutes
- Progress: heatmap, streaks, weekly review, slips
- You: devices, partner, themes, permissions health, export
- Block screen: what is left, "Do it now", emergency pass small and honest
- Add habit: 3 steps max, sensible defaults, templates
- Onboarding: pick 1 habit, pick 1 app, grant permissions, done. Under 2 minutes.

## Screen definition of done
Empty, loading, error and full states. Light and dark. Font 200%. TalkBack labels.
Roborazzi screenshot for each; look at the PNG before you claim it looks right.
Copy: short, plain, second person. No guilt, no hype.
