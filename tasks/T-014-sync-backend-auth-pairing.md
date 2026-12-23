---
id: T-014
title: Sync backend, auth, pairing
status: todo
tier: strong
deps: [T-013, T-002a]
locks: [gradle, db-schema, manifest]
build: yes
---
## Read
docs/SYNC.md

## Do
Create :sync. Supabase SQL with RLS in supabase/. Push/pull, realtime, QR key pairing. Human creates the project.

## Done when
SYNC.md done test passes on two installs; RLS test with a second user is denied.

## Plan

## Result
