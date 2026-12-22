---
id: T-004b
title: Event repository: codec and Flow of State
status: todo
tier: any
deps: [T-004]
locks: [gradle]
build: yes
---
## Read
docs/ARCHITECTURE.md (data flow), docs/memory/adr/0001-event-log.md

## Do
Add a kotlinx.serialization codec for every HabitEvent and an EventRepository in
:core:data that appends events and exposes `Flow<HabitState>` (fold the decoded log).
Unknown event types are skipped, never crash.

## Done when
Codec round trip for every event type; Flow emits the folded state; verify passes.

## Plan

## Result
