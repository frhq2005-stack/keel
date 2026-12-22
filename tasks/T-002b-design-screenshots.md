---
id: T-002b
title: Design screenshots with Roborazzi
status: todo
tier: any
deps: [T-002]
locks: [gradle]
build: yes
---
## Read
docs/DESIGN.md (Screen definition of done)

## Do
Add Roborazzi + Robolectric to :core:design. Screenshot DesignGallery in light, dark and
font scale 2.0. Look at the PNGs before claiming they look right. Keep screenshots small.

## Done when
`./gradlew :core:design:testDebugUnitTest -Proborazzi.test.record=true` writes the three PNGs
and a normal run passes against them.

## Plan
1. Add Robolectric 4.18.1 + Roborazzi 1.82.0 and the Compose test rule to :core:design.
2. Screenshot DesignGallery in light, dark and font scale 2.0 (Robolectric native graphics).
3. Record the PNGs, look at each one, fix what is wrong, record again.
4. Run the tests in verify mode and the full verify.sh.

## Result
Now works:
- Roborazzi 1.82.0 + Robolectric 4.18.1 + Compose ui-test wired into `:core:design` (`testOptions.unitTests.isIncludeAndroidResources = true`).
- `DesignScreenshotTest` captures `DesignGallery` in light, dark and font scale 2.0 (`LocalDensity` fontScale). PNGs committed: `core/design/src/test/screenshots/{light,dark,font-200}.png` (1233x2673).
- Record: `./gradlew :core:design:testDebugUnitTest -Proborazzi.test.record=true` (the build maps it to the Roborazzi system property). Normal runs verify against the PNGs by default.
- I looked at all three PNGs. They showed two real bugs, which I fixed and re-recorded: an unchecked habit drew a checkmark, and dark mode text stayed black (now a `Surface` supplies `onBackground` content color).
- Verify-mode run: `./gradlew :core:design:testDebugUnitTest` -> BUILD SUCCESSFUL.
- `./scripts/verify.sh` -> `OK  APK: dist/keel-7beb62c.apk` (exit 0).

Not tested on a device: screenshots are Robolectric renders, not a phone.
