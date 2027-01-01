# MERGE_EVIDENCE: <PR / ticket>

- **Ticket:** `<TICKET link>`
- **Spec / ADR:** `<SPEC link> / <ADR link>`
- **Risk track:** `<Fast / Standard / High-Assurance>`
- **PR:** `<link>`
- **Author:** `<@author>`
- **Reviewer / approver:** `<@engineer, not author>`
- **CI commit:** `<SHA>`

## Dual Verdicts

| Verdict | Result | Evidence / notes |
|---|---|---|
| **Code Verdict** — correctness, scope, simplicity, security, maintainability | `<pass / fail / needs-changes>` | |
| **Test-Diff Verdict** — tests actually prove the change; no weakening, deletion, or silencing | `<pass / fail / needs-changes>` | |

> High-Assurance requires both verdicts explicit. A `fail` blocks merge. A reviewer with zero author context should be able to reproduce the verdict from this packet and the diff.

## Three Landing Questions

1. **Did required tests pass on this exact commit?** `<yes / no — missing or unrun = no>`
2. **Is any serious finding, hold, rejected approval, or secret-like text open?** `<no / yes — any open = block>`
3. **Did a change that can't be undone get its second look?** `<This can be undone by <how>. | Can't be undone: <harm> — read by <non-author> on <SHA>>`

## Change Summary and Scope

- **What changed (intent):**
- **Files / modules touched:**
- **Acceptance criteria met:**
  - [ ] <criterion link>
- **Non-goals respected:** `<yes/no + notes>`
- **Out-of-scope changes found:** `<none / list>`

## Verification Evidence

| Check | Command | Result | Notes |
|---|---|---|---|
| Unit tests | `<command>` | `<pass/fail/not-run>` | |
| Integration / e2e | `<command>` | | |
| Lint / format / typecheck | `<command>` | | |
| Build | `<command>` | | |
| Security scan / Scorecards | `<command/run link>` | | |

- **Auto-retry rounds used:** `<0-2>` / 2
- **Step/turn/budget cap reached?** `<no / yes — escalated to human>`
- **Unchecked areas / residual risk:**
- **Canonical `no_claim` drift classes** (verbatim from `docs/checklists/digital-twin.md` §3; mark each applicable class explicitly):
  1. Unannounced upstream schema or error-code changes.
  2. Undocumented provider prose conventions parsed by clients.
  3. Edge transport mechanics (real TLS, HTTP/2 resets, proxy timeouts, CDN chunking).
  4. Live provider/account policies (3DS/fraud scoring, hosted OAuth UI, quotas, retry timing).

## Test-Diff Evidence

- **Test files added:**
- **Test files modified (why):**
- **Test files deleted/skipped:** `<none; any skip must have linked human approval>`
- **Test configuration / harness changes:**
- **New regression coverage:**

## Security, Dependency, and Lockfile Diff

- **Security findings and disposition:**
- **Dependency changes (direct/transitive):**
- **Lockfile diff (file + summary):**
- **Protected paths touched** (`.github/`, `.opencode/`, `.agents/`, `scripts/`, `evals/`, `CODEOWNERS`, `AGENTS.md`, `opencode.jsonc`, test dirs): `<list or none>`
- **Secrets scan result:** `<pass/fail>`
- **Untrusted input handling reviewed:** `<yes/no — sanitized marker present>`

## Blast Radius

- **Users / services / environments affected:**
- **Data or schema migration impact:**
- **Feature flags / compatibility:**
- **Observability required after merge:**

## Rollback / Halt Plan

- **Rollback method (revert / flag off / restore):**
- **Max tolerable exposure / canary window:**
- **Halt trigger and owner:**
- **Post-rollback verification:**

## Human Sign-Off (Author ≠ Approver)

- [ ] Author confirms evidence: `<name>`
- [ ] Engineer reviewer approves Code Verdict (not author): `<name>`
- [ ] Engineer reviewer approves Test-Diff Verdict (not author): `<name>`
- [ ] Product owner scope approval (link): `<name>`
- [ ] Tech lead design sign-off (Standard/High-Assurance): `<name>`
- [ ] Release manager production approval (Deploy stage): `<name>`
