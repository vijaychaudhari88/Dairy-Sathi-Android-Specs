# Lean Review, Scale & Debt Checklist (Lazy-Loaded)

Load during **Phase 7 (`sdlc-review`)** when auditing diffs for bugs, load limits, bloat, or code-level deferrals. Report only; never edit code or weaken gates.

## 1. Concrete-Case, Caller & Boundary Checks

- **Concrete case:** Require a specific failing input or scenario before reporting a bug or blocker. No concrete case, no finding.
- **Caller grep:** Grep every caller (including tests, config, and string refs) before deleting code or changing interfaces.
- **Boundary ±1:** Test values just below and just above every changed limit against the code's own rule, not only ticket examples.
- **Expected-load scale:** Judge against stated load (single-user CLI vs. concurrent service); flag check-then-write races, unbounded growth, N+1 loops, and per-process mutable state.

## 2. Lean Cut Tags & Never-Cut Guardrails

- **Cut tags:** Label every lean suggestion with `delete`, `reuse <path>`, `stdlib`, `yagni`, `merge`, or `split-by-job` (never split by line count). Optional summary: `Lean: -<N> lines possible.`
- **Never cut:** Correctness invariants, auth/tenant checks, boundary/input validation, explicit error handling preventing data loss, accessibility, or tests.
- **Named limits:** Skip code carrying a `shortcut:` or `DEFERRED:` comment whose stated limit has not been crossed.
- **Finding format:** For non-obvious findings, use four concise parts: **What this is** / **Problem** / **Fix** / **If we skip it**.

## 3. In-Code `shortcut:` / `DEFERRED:` Debt Scan

- Run read-only: `git grep --no-index --exclude-standard -nE '(#|//|/\*) ?(shortcut|DEFERRED):'`
- Report each match as: `<file>:<line>, <simplified>. ceiling: <limit>. upgrade: <trigger>.`
- Flag any entry missing an upgrade path or revisit trigger as **`no-trigger`**.
- If no matches exist, note `No shortcut debt.`

## 4. Escalation, Edge Cases & Gate Integrity

- **Irreversible-harm gate:** Write in one line what a revert won't undo, and for whom. Trigger second-reader / cross-cutting review only for data loss, private data/access exposure, money/messages sent, permanent release/number, people hurt, or outside code trusted; otherwise stay single-reader.
- **4 edge-case checks:** Check sentinels (`null`/`undefined`/`0`/`""`/falsy), side effects (`process.env`, module/shared state), call ordering before throws/returns, and widened guards before reporting clean.
- **Gate-integrity & zero-run:** Treat any unjustified gate-scan hunk as a finding; flag `process.env.CI` / `NODE_ENV === 'test'` sniffing in product code (`RH-12`), numeric threshold/coverage/timeout/retry moved in the relaxing direction (`RH-15`), and `ZERO-RUN` green exits (`0 tests ran`, `PL-2`).
- **Two-axis separation:** Report **Standards** (documented repo rules + smell judgement calls; repo rules override baseline) and **Spec** (missing/partial requirements, scope creep, wrong behavior) in separate sections — never merge or rerank findings across axes.
- **Doc-drift check (shallow-safe):** Compare last-touch commits with `git merge-base --is-ancestor` after checking `git rev-parse --git-path shallow`; report `"can't tell"` on shallow boundaries, divergent history, or missing paths (never report `"current"`).
- **Changelog append-only:** Append dated changelog entries explaining *why*; never rewrite or collapse earlier entries.
