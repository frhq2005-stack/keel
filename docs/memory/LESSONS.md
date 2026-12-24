# Lessons (append only; one bullet each: symptom -> cause -> fix)
- Kotlin plugin error on AGP 9 -> Kotlin is built in -> remove org.jetbrains.kotlin.android
- "Gradle build daemon disappeared" or test executor connect timeout after 120 s -> the phone's low-memory killer reaps background JVMs when several builds/tests run -> keep `org.gradle.daemon=false`, `parallel=false`, `workers.max=2`, capped Kotlin daemon, and run heavy Robolectric tests alone with `--max-workers=1`
- `KeelNavTest` `AppNotIdleException: Compose did not get idle after 1 attempts in 60 SECONDS` in full `verify.sh` but green alone -> several Robolectric test JVMs competing for the phone's CPU/memory starve Compose's idling loop -> `scripts/verify.sh` now passes `--max-workers=1` (all assertions unchanged)
