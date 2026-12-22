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

## Result
