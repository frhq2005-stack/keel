---
id: T-000
title: Machine and repo check
status: todo
tier: any
deps: []
locks: []
build: no
---
## Read
AGENTS.md

## Do
Check JDK 17+, Android SDK, git push access, `android` CLI (developer.android.com/tools/agents). Run `android init`. Install nothing risky without asking. Write tool versions in the Result. If there is no phone or emulator, say so.

## Done when
Result lists versions found, what is missing, and exact commands for the human.

## Plan
1. Check host tools: JDK, Gradle, Android SDK, adb, git/remote.
2. Try `android init` and record the exact result.
3. Record versions, gaps and commands for the human in Result.
4. Checkpoint the card.

## Result
Host: Android phone, Ubuntu 24.04 userland, Linux aarch64, 8 cores, 7.5 GB RAM.

Found:
- JDK: OpenJDK 21.0.13.1 (Ubuntu build), `java -version` -> 21.0.13.1+2-1-24.04.1-Ubuntu. Meets JDK 17+.
- Gradle: 8.11.1 at `/tmp/opencode/gradle-8.11.1/bin/gradle` (no wrapper in the repo yet; T-001 adds it).
- Android SDK: `/root/android-sdk` (ANDROID_HOME is NOT set). Platforms: android-34, 35, 36, 37.0, 37.2. Build-tools: 35.0.0, 36.0.0, 37.0.0. cmdline-tools latest (sdkmanager 12.0), NDK and cmake present.
- adb: `/usr/bin/adb` works (aarch64). `adb devices` -> empty list.
- git: repo initialized, origin = https://github.com/frhq2005-stack/keel (private). Push access proven: `claim/T-000` was pushed by start.sh.

Missing / does not work:
- `android` CLI is not installed: `android init` -> `bash: android: command not found` (exit 127). Google publishes the Linux Android CLI only for x86_64 (`https://dl.google.com/android/cli/latest/linux_x86_64/...`); this host is aarch64, so I did not install it. `android init` was NOT run.
- Many binaries in `/root/android-sdk` are x86-64: `/root/android-sdk/platform-tools/adb version` -> `Illegal instruction`. Native aarch64 tools exist in `/usr/lib/android-sdk` (adb, aapt2), and earlier sessions left `/root/aapt2-qemu/aapt2` and `/root/aapt2-x86_64/aapt2`. Expect aapt2/qemu work in the build task.
- No phone or emulator is reachable from this environment: `adb devices` is empty, `/root/android-sdk/emulator` and `system-images` do not exist, `avdmanager list avd` is empty.
- `.github/workflows/android.yml` is on disk but not in git: the gh OAuth token has no `workflow` scope, so the first push was rejected with `refusing to allow an OAuth App to create or update workflow ... without workflow scope`. It is listed in `.git/info/exclude` until that is fixed.

Commands for the human:
1. `export ANDROID_HOME=/root/android-sdk` (or `echo "sdk.dir=/root/android-sdk" > local.properties`).
2. `gh auth refresh -s workflow` on a machine with a browser, then `git add -f .github/workflows/android.yml && git commit -m "ci: android workflow" && git push`.
3. To test an APK on a real phone: `adb install -r dist/keel-*.apk` from a machine with USB access, or download the debug-apk artifact from GitHub Actions.
4. Re-run `android init` once an arm64 Android CLI build exists.
