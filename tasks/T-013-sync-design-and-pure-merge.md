---
id: T-013
title: Sync design and pure merge
status: todo
tier: strong
deps: [T-007]
locks: []
build: yes
---
## Read
docs/SYNC.md

## Do
HLC, event merge, block rule tighten/loosen merge. No network yet.

## Done when
Shuffled-order tests converge.

## Plan
1. Pure domain SyncMerge: fold event lists in any order; Ticks set-union, last-writer-wins for plans, block rule tighten/loosen semantics, emergency passes/soft dismisses accumulate.
2. Tests with shuffled event order proving convergence for commutative types.
3. verify.sh, checkpoint, finish.

## Result
