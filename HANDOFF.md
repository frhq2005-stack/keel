# HANDOFF (read me first, update me last)

One page of manual context so a new session can continue without the old chat.
The repo is the memory: if it is not here and pushed, it did not happen.

## How to use
1. At the start of a session: read this file, then `AGENTS.md`, then run
   `./scripts/start.sh <agent-id>`.
2. At the end: rewrite "Current state", "Next" and "Open issues", then commit and push
   (through the normal task flow, or directly for this file alone).

## Current state
- Date: 2026-12-24. Branch `main`. Last commit: T-017a (accents, icon choice, accent-aware overlay).
- Done: T-000 (machine check), T-001 (skeleton + first APK), T-002 (design system),
  T-002b (Roborazzi screenshots), T-002a (Instrument restyle: new palette, block readout,
  tactile Key/Dial/Segmented/Slide/Toggle, restyled components), T-003 (habit domain),
  T-004 (Room event store), T-004b (event codec + repository Flow), T-005 (Navigation 3
  shell, Today screen, add habit, tick + undo, persisted through Room), T-006 (`:enforce`
  spike: usage access + overlay permission flow, foreground watcher service, block
  overlay for one hard-coded package, ADR 0003), T-007 (pure block rules and `decide()`),
  T-008 (block groups stored in the log, app picker + group editor, real overlay
  with habits left, permission health, boot restore), T-009 (daily reminder with
  Done/Snooze and a Glance today widget), T-011 (bounded consequences, slip journal
  and weekly pattern), T-012 (Progress tab: consistency chart, range totals, stats
  and weekly review), T-017 (first-run onboarding: habit, app, permissions, watch),
  T-019 (watcher diagnostics; overlay moved to the main thread after a no-block report),
  T-017a (You appearance: 6 accents, 3 launcher icons, accent-aware block overlay).
- Modules: `:app`, `:core:design`, `:core:domain`, `:core:data`, `:enforce`. All tests
  and `./scripts/verify.sh` pass as of the last commit.
- The app opens on a four-tab Navigation 3 shell. Today is real; Focus manages
  permissions, the watcher and block groups; Progress and You are placeholders. The
  design system is Instrument now; screens keep their old layouts until their restyle.

## Next
- T-017b (import/export), T-010 (strictness) and T-013 (sync design) are ready.
  T-010 (strictness) and T-013 (sync design) are the next strong tasks; run with `--strong`.
- The human must retest blocking on the phone with T-019: the Focus line now says which
  app was seen and what was decided. Also still open: ADR 0003 numbers, the T-008 reboot
  restore, the T-009 reminder/widget, the T-002a haptics and onboarding under 2 minutes.
- Read `docs/DESIGN.md` and `docs/design/reference.html` before UI work. Use
  `:core:design` components and tokens; no raw colors, dp or sp in feature code.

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
- The Navigation 3 back stack is not saved across process death yet (keys are not
  serializable); reopening the app lands on Today.
- There is no delete-habit event yet, so a habit added by mistake cannot be removed.
- `EventMetaFactory` uses a local timestamp + counter as HLC until sync (T-013) lands.
- ADR 0003 (watcher delay, battery, service survival) is **not yet measured**: the human
  must test on a real phone and fill it in.
- The watcher's status is in-process only; after process death the ongoing
  notification is the honest signal. Reboot restore is code only until a human tests it.
- `decide()` is wired into the watcher now, but earned time bank spending, editing a
  group and website targets have no UI yet. The real launcher, keyboard and dialer
  essentials are resolved on the device but not yet tested there.
- T-008 reboot restore is code only until the human tests it on the phone.

## Rules that keep going well
- One card per session; split big cards; checkpoint after every working step.
- Never say something works unless it was run. Never weaken a test.
- UI renders state and emits events; business logic stays out of composables.
- All tokens live in `:core:design`; no raw colors, dp or sp in feature code.
