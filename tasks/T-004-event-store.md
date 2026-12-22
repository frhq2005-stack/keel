---
id: T-004
title: Event store
status: todo
tier: any
deps: [T-003]
locks: [db-schema, gradle]
build: yes
---
## Read
docs/ARCHITECTURE.md (data flow), adr/0001

## Do
Create :core:data with Room event table (id, deviceId, hlc, schema, type, payload). Repository exposes Flow<State>. Export schema.

## Done when
Round trip test; duplicate insert changes nothing; data survives app restart.

## Plan

## Result
