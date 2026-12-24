---
id: T-017c
title: App lock
status: todo
tier: any
deps: [T-017]
locks: [gradle, manifest]
build: yes
---
## Read
docs/PRODUCT.md D5, docs/PLATFORM.md

## Do
Optional biometric or device-credential lock on opening Keel, with a short grace period.
No lockout that traps the user: the device credential is always a way in.

## Done when
The lock asks on a cold start and after the grace period, not on rotation; a fake
authenticator drives the tests.

## Plan

## Result
