---
id: T-012
title: Stats, heatmap, weekly review
status: todo
tier: any
deps: [T-005, T-002a]
locks: []
build: yes
---
## Read
docs/PRODUCT.md H5, D6; DESIGN.md

## Do
Progress tab with per-habit and overall views.
Consistency chart (docs/DESIGN.md): GitHub-style grid in a tile, weeks are columns, 7 rows,
3 dp gap, scrolls sideways and opens at today. 5 levels from `well` to `ink` by share of due
habits done; today has an accent ring; days with nothing due show a small centre dot. Tap or
drag across cells: tick haptic, readout below shows "Wednesday 17, 3 of 4". Month labels on
top, day/month/year switch beside it, drawn on one Canvas. TalkBack: a text summary plus
previous and next day actions. Draw it ourselves; kizitonwose/Calendar (MIT) HeatMapCalendar
only if that proves hard.

## Done when
Fast with 3 years of fake data.

## Plan

## Result
