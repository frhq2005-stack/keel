---
id: T-004b
title: Event repository: codec and Flow of State
status: done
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
Now works:
- kotlinx.serialization 1.11.0 codec for every `HabitEvent`, with stable `@SerialName` tags and custom serializers for `LocalDate`, date ranges and `DayOfWeek` (all in `:core:domain`, still pure Kotlin).
- `EventCodec` maps `HabitEvent` to `EventEntity` and back; unknown or corrupt payloads decode to null instead of crashing.
- `EventRepository`: `state: Flow<HabitState>` folds the decoded log, `append(event, meta)` returns false when the event id is already stored.
- Tests: every event type round trip, row columns, unknown/corrupt payload skipped; Flow emits the folded state, duplicate append changes nothing, a broken row does not hide good ones.
- `./gradlew :core:data:testDebugUnitTest` -> BUILD SUCCESSFUL.
- `./scripts/verify.sh` -> `OK  APK: dist/keel-41ba1bc.apk` (exit 0).

Not tested on a device.
