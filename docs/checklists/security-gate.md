# Security Audit Gate (Lazy-Loaded)

Load during **Phase 7 (`sdlc-review`)** only for `full`, **High-Assurance**, `backend-api`, or CI (`.github/workflows/`) PRs. Report only; never edit code or weaken gates.

## 7-Question False-Positive Gate

Run every candidate finding through all 7 questions before escalating:

1. **Reachable?** Is the code path reachable in production (not dead code or test-only)?
2. **Untrusted input?** Does data originate from an external, user, webhook, or file source?
3. **Trust boundary?** Does the input cross a privilege, tenant, or network boundary?
4. **Control gap?** Does it bypass authentication, authorization, or tenant isolation?
5. **No upstream mitigation?** Is validation, escaping, or sandboxing absent or bypassable?
6. **Concrete exploit path?** Can you trace `source -> transform -> sink` with realistic inputs?
7. **Reproducible proof?** Is there a concrete request, diff line, or test demonstrating impact?

## 3-Verdict Contract

Assign exactly one verdict per finding (do not inflate speculative concerns into blockers):

- **`confirmed`** — Passes all 7 questions with cited `file:line` evidence; blocks merge if High/Critical.
- **`needs_validation`** — Plausible boundary risk missing one runtime/environment fact; state the exact verification step needed.
- **`rejected`** — Fails the gate (unreachable, trusted-only, or mitigated); note a 1-line rationale and close.

## High-Signal Agentic & AppSec Checks

- **Post-DNS SSRF (TOCTOU / rebinding):** Resolve hostnames and validate the final IP at connect time, not only URL parse time. Block loopback (`127.0.0.0/8`, `::1`), private (`10/8`, `172.16/12`, `192.168/16`), link-local/metadata (`169.254/16`), IPv4-mapped IPv6 (`::ffff:127.0.0.1`), and non-HTTP(S) schemes.
- **GitHub Actions script injection:** Flag `${{ github.event.* }}`, `github.head_ref`, or untrusted outputs interpolated directly inside `run:` shell commands; pass via `env:` instead.
- **Auth, CSRF & tenant isolation:** Verify timing-safe secret/HMAC comparison, CSRF checks on state-changing routes, and strict tenant scoping across REST, queries, and real-time streams (SSE/WebSockets).
- **Injection & export safety:** Confirm parameterized queries, `shell=False` command execution, escaped DOM rendering (no unsafe HTML sinks), and CSV formula neutralization (`=`, `+`, `-`, `@`, `\t`, `\r`).
- **Secrets & Rule of Two:** Zero `.env*`, private keys, or tokens in diffs/logs; verify untrusted input + live secrets + write/egress are never combined in one agent or endpoint.
- **Supply chain & CI gates:** Flag manifest/lockfile edits, unpinned actions, broadened `permissions:`, or skipped/weakened tests.
- **Deferred debt:** Record accepted non-blocking Low findings as `DEFERRED: <issue> — <reason> — <trigger to fix>`.
