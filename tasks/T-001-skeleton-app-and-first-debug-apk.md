---
id: T-001
title: Skeleton app and first debug APK
status: done
tier: any
deps: [T-000]
locks: [gradle]
build: yes
---
## Read
docs/ARCHITECTURE.md

## Do
Create a minimal Compose app (`android create` template if suitable). Modules :app and :core:domain only. Version catalog with pinned stable versions. Committed config/debug.keystore, `.debug` suffix, git hash in versionName. .gitignore must keep the keystore.

## Done when
`./scripts/verify.sh` prints an APK path. App opens to a placeholder Today screen.

## Plan
1. Pin versions in `gradle/libs.versions.toml` from current Android docs.
2. Add Gradle 9.8.2 wrapper, root build files and `:app` + `:core:domain`.
3. Compose placeholder Today screen; pure-Kotlin Habit model with a unit test.
4. Commit `config/debug.keystore`, `.debug` suffix, git hash in versionName.
5. Solve the aarch64 SDK (x86-64 aapt2) gap and run `./scripts/verify.sh`.

## Result
Now works:
- `:app` (Compose, Material 3) opens to a placeholder Today screen; `:core:domain` is a pure-Kotlin module with `HabitId` value class, `Habit` and unit tests.
- `./scripts/verify.sh` -> `OK  APK: dist/keel-e8d93e7.apk` (test + assembleDebug + lintDebug all green).
- APK checked with aapt2: `package: name='com.keel.debug' versionCode='1' versionName='0.1.0-e8d93e7' minSdkVersion:'29' targetSdkVersion:'37'`, label `Keel`.
- Debug keystore committed at `config/debug.keystore` (alias androiddebugkey); `.gitignore` keeps it; `applicationIdSuffix = ".debug"`; versionName ends with the git short hash.

Pinned versions (gradle/libs.versions.toml): AGP 9.5.3, Kotlin/KGP 2.5.0 (AGP built-in Kotlin; no kotlin-android plugin), Gradle 9.8.2, Compose BOM 2026.12.00 (Compose 1.13.1), activity-compose 1.13.0, JUnit 4.13.2. compileSdk 37 minor 2, targetSdk 37, minSdk 29, JDK 21, Java target 17.

Machine notes (needed again next session):
- SDK: /root/android-sdk; set `sdk.dir` in local.properties.
- The SDK's adb/aapt2 are x86-64 and crash on this arm64 phone. `~/.gradle/gradle.properties` sets `android.aapt2FromMavenOverride=/root/aapt2-qemu/aapt2` (qemu-x86_64-static wrapper), which made the build work.
- Compose 1.13.1 requires compileSdk 37.1+, hence `compileSdkMinor = 2`.

Not tested on a device: no phone or emulator is reachable from this environment. APK was validated statically only.

APK: dist/keel-e8d93e7.apk (copy in /root/projects/inbox/keel-debug.apk after verify).
