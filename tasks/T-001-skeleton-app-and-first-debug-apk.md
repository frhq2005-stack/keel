---
id: T-001
title: Skeleton app and first debug APK
status: todo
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

## Result
