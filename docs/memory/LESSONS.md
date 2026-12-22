# Lessons (append only; one bullet each: symptom -> cause -> fix)
- Kotlin plugin error on AGP 9 -> Kotlin is built in -> remove org.jetbrains.kotlin.android
- "Gradle build daemon disappeared" or test executor connect timeout after 120 s -> the phone's low-memory killer reaps background JVMs when several builds/tests run -> keep `org.gradle.daemon=false`, `parallel=false`, `workers.max=2`, capped Kotlin daemon, and run heavy Robolectric tests alone with `--max-workers=1`
