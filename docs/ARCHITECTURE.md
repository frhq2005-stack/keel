# Architecture

## Stack (checked 2026-12-22; re-check before first build, then pin)
- Kotlin 2.4.x, AGP 9.5.x (built-in Kotlin), Gradle version per AGP release notes, JDK 17+
- compileSdk/targetSdk 37, minSdk 29
- Jetpack Compose BOM 2026.11.01 or newer stable (Compose 1.13), Material 3 1.5.x
- Navigation 3 (1.2.x), Lifecycle ViewModel, Coroutines + Flow
- Room 3 (3.0.x, package `androidx.room3`, differs from Room 2: read docs first)
  If two honest attempts fail, use Room 2.8.x and write an ADR.
- DataStore, WorkManager, Glance (widgets), kotlinx.serialization
- Sync: Supabase (Postgres, Auth, Realtime) via supabase-kt; Tink for encryption
- DI: plain constructor injection through one `AppContainer`. No Hilt until it hurts.
- Tests: JUnit, Turbine, Roborazzi screenshot tests. Release: R8 + Baseline Profiles.
Stable releases only. No alpha libraries without an ADR.

## Modules
    :app             wiring, navigation, AppContainer
    :core:domain     pure Kotlin: Habit, Schedule, Streak, BlockRule, Consequence, Event
    :core:data       Room, DataStore, repositories
    :core:design     theme, tokens, components, motion
    :enforce         usage watching, block overlay, services, VPN, device admin
    :sync            event log upload/download, crypto
    :feature:<name>  one screen family: State, Event, ViewModel, composables
Dependencies point inward. Features never depend on each other.
Create a module only when a task first needs it.

## Data flow
    UI event -> ViewModel -> append domain Event -> store
    store Flow<List<Event>> -> fold in :core:domain -> State -> UI
    enforce reads the same State: decide(rules, progress, now, foregroundApp) -> Verdict
The event log is the source of truth. Tables of current state are rebuildable caches.
This one decision gives undo, history, sync and audit.

`decide()` is one pure function with exhaustive tests. Services only ask it and obey.

## Adding a feature (keep this true)
1. Domain types and pure functions with tests
2. New Event variant (never rename or remove an old one; bump schema version)
3. Data: fold + migration test
4. Feature module: State / Event / ViewModel / screen + screenshot test
5. Register one route in :app
If a feature needs edits in many unrelated places, fix the seam first.

## Debug APK
- Committed `config/debug.keystore` so APKs from any machine upgrade each other.
- `applicationIdSuffix = ".debug"`, versionName includes the git short hash.
- verify.sh copies the APK to `dist/`; CI uploads it as an artifact on every push.

## Performance budget (measure on a 3 GB RAM device or emulator)
Cold start under 1 s on release build; no dropped-frame spikes while scrolling Today;
APK under 25 MB; watcher service must not poll while the screen is off.
