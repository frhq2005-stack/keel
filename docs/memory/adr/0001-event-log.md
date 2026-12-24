# ADR 0001: append-only event log is the source of truth
Why: undo, history, offline sync and audit from one mechanism.
Cost: folds and migrations need tests; old event types live forever.
