---
id: T-017b
title: Import and export
status: todo
tier: any
deps: [T-004b]
locks: []
build: yes
---
## Read
docs/PRODUCT.md D5, docs/ARCHITECTURE.md (data flow)

## Do
Export everything (habits, events, block groups) to a versioned JSON file, and import
Loop/CSV habit data. Nothing leaves the device unless the user shares the file.

## Done when
A full export re-imports identically into a fresh database (round-trip test), and a sample
Loop CSV imports with a written mapping.

## Plan

## Result
