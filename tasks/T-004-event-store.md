---
id: T-004
title: Event store: Room table and DAO
status: done
tier: any
deps: [T-003]
locks: [db-schema, gradle]
build: yes
---
## Read
docs/ARCHITECTURE.md (data flow), adr/0001

## Do
Create :core:data with Room event table (id, deviceId, hlc, schema, type, payload).
Append-only DAO (insert with IGNORE, ordered Flow). Export schema.
(The event codec and the repository Flow<State> are split into T-004b.)

## Done when
Round trip test; duplicate insert changes nothing; data survives app restart.

## Plan
1. Pin Room 3.0.3 + KSP in the version catalog, add :core:data.
2. EventEntity, EventDao, KeelDatabase with schema export.
3. Robolectric tests: round trip, duplicate, restart, schema file.

## Result
Now works:
- `:core:data` on Room 3.0.3 (package `androidx.room3`) with KSP 2.3.16: `EventEntity` (`events`: id PK, deviceId, hlc, schema, type, payload), `EventDao` (`observeAll(): Flow`, `getAll`, `count`, `insert` with `OnConflictStrategy.IGNORE`) and `KeelDatabase` v1 with `exportSchema = true`.
- Schema exported to `core/data/schemas/com.keel.data.KeelDatabase/1.json` (checked: `events` table with `id` PK).
- Robolectric tests: round trip (both `getAll` and the Flow, ordered by hlc), duplicate insert returns -1 and keeps the original payload, file database survives close/reopen, schema file exists.
- `./gradlew :core:data:testDebugUnitTest` -> BUILD SUCCESSFUL (4 tests).

Not done here: `EventRepository` exposing `Flow<HabitState>` and the event codec are T-004b. Not tested on a device.
