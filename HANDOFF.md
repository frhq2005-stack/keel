# HANDOFF (read me first, update me last)

One page of manual context so a new session can continue without the old chat.
The repo is the memory: if it is not here and pushed, it did not happen.

## How to use
1. At the start of a session: read this file, then `AGENTS.md`, then run
   `./scripts/start.sh <agent-id>`.
2. At the end: rewrite "Current state", "Next" and "Open issues", then commit and push
   (through the normal task flow, or directly for this file alone).

## Current state
- Date: 2026-12-22. Branch `main`. Last commit: `8c06c81 T-004b: done (laptop-a)`.
- Done: T-000 (machine check), T-001 (skeleton + first APK), T-002 (design system),
  T-002b (Roborazzi screenshots), T-003 (habit domain), T-004 (Room event store),
  T-004b (event codec + repository Flow).
- Modules: `:app`, `:core:design`, `:core:domain`, `:core:data`. All tests and
  `./scripts/verify.sh` pass as of the last commit.
- The app UI is still the placeholder Today screen. The data and design layers are ready.

## Next
- T-005: Today screen and add habit (Navigation 3 shell, four tabs, real habit list,
  tick + undo, add habit in 3 steps or fewer). Then the branding pass and polish.
- Read `docs/DESIGN.md` and `docs/PRODUCT.md` M1 before coding.
- Use the `DesignGallery`, `HabitRow`, `ProgressRing`, `PrimaryButton`, `EmptyState` that
  already exist in `:core:design`.

## Environment facts (this phone)
- Repo: `/root/projects/habit-kit`, origin `https://github.com/frhq2005-stack/keel` (public).
- Android SDK: `/root/android-sdk`; put `sdk.dir` in `local.properties`.
- SDK tools are x86-64 and crash on arm64: `~/.gradle/gradle.properties` sets
  `android.aapt2FromMavenOverride=/root/aapt2-qemu/aapt2`.
- Builds are slow (minutes) and the memory killer reaps daemons: `org.gradle.daemon=false`,
  `parallel=false`, `workers.max=2` are set in `gradle.properties`. Run heavy Robolectric
  tests alone with `--max-workers=1`.
- No phone or emulator is reachable from the agent shell: APKs can only be checked
  statically here; the human installs them.
- APK drop for the human: `/sdcard/Download/OpenCode/inbox/` (ZArchiver can see it).

## Open issues
- `.github/workflows/android.yml` is on disk but not in git: the gh token lacks
  `workflow` scope. Fix with `gh auth refresh -s workflow`, then `git add -f` and push.
- The `android` CLI is not installed (Google ships Linux x86_64 only; this phone is arm64).
- Navigation 3 and Room 3 APIs are new: check the official docs before using them, do not
  rely on memory.

## Rules that keep going well
- One card per session; split big cards; checkpoint after every working step.
- Never say something works unless it was run. Never weaken a test.
- UI renders state and emits events; business logic stays out of composables.
- All tokens live in `:core:design`; no raw colors, dp or sp in feature code.
