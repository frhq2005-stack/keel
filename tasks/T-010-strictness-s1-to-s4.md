---
id: T-010
title: Strictness S1 to S4
status: todo
tier: strong
deps: [T-008, T-002a]
locks: [manifest, db-schema]
build: yes
---
## Read
docs/PLATFORM.md (uninstall); PRODUCT.md M3

## Do
Delayed loosening, emergency pass, optional device admin, clock tamper handling.

## Done when
Tests for every bypass in the skill list; exit path always exists.

## Plan
1. Pure domain: S1/S2/S3 strictness per group, loosening queue (1-72 h), S4 emergency pass (2/month, 15 min, logged), soft dismiss (15 s wait, 15 min relief), clock/reboot-safe expiry.
2. Event log additions; move EventMetaFactory/DeviceId to `:core:data` so the watcher can log exits too.
3. Watcher: apply due commits, soft dismiss and emergency pass, S1 countdown + S4 button in the overlay.
4. Device admin S3: opt-in with plain warning, receiver/manifest/xml, explicit deactivation; Focus strictness and pass UI.
5. Tests for every bypass in enforcement-check; screenshots; `verify.sh`, checkpoint, finish.

## Result
