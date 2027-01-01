---
phase: 3
status: proposed # proposed | approved | implemented
base_spec: docs/designs/<feature>.md
inputs: []
gate_verdict: pending
sync_commit: ""
---

# SPEC-DELTA-<id>: <short title>

Use for brownfield edits to an already-shipped spec instead of rewriting the full design doc.

## ADDED Requirements

- `<REQ-ID>`: <new behavior and testable acceptance criterion>

## MODIFIED Requirements

- `<REQ-ID>`: <previous behavior> -> <new behavior and reason>

## REMOVED Requirements

- `<REQ-ID>`: <deprecated behavior, migration note, and compatibility impact>

## 5-Item Spec-Ready Gate (Before EGM Wave 1)

- [ ] `base_spec` linked and untouched outside declared deltas.
- [ ] Non-goals and out-of-scope boundaries stated explicitly.
- [ ] Trust boundaries and numeric limits checked against the request.
- [ ] Every delta requirement maps to a concrete verification check.
- [ ] Rollback / backward-compatibility impact noted.
