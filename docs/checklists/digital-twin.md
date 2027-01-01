# Digital Twin Checklist — External API & Webhook QA (Lazy-Loaded)

Load during **Phase 6 (`sdlc-qa`)** when verifying external APIs, webhooks, OAuth, billing, or queues without live keys. Supplements unit tests and review; never replaces them.

## 1. 4-Tier Router (Buy Before Build)

1. **Tier 1 — Official simulator:** `stripe-mock`, Stripe CLI (`trigger`/`listen`), LocalStack, or emulator.
2. **Tier 2 — Spec-driven proxy:** Prism, WireMock, Microcks, or Pact against pinned contracts under `tests/contracts/<service>/` (dereferenced offline `$ref`s; regular files only, no symlinks or `..`).
3. **Tier 3 — Synthetic cassettes:** MSW, Polly.js, or vcrpy for read-heavy APIs. Refuse live keys (`sk_live_*`, `rk_live_*`, `pk_live_*`); project responses through a pre-write field allowlist (never check in scrubbed prod dumps).
4. **Tier 4 — Minimal local HTTP twin:** Only for stateful idempotency, HMAC webhooks, or fault injection (`429`, retries).

## 2. Safety & Wire-Contract Rules

- **Fail-closed loopback `BASE_URL`:** Allow only plain `http://` on `127.0.0.1`, `localhost`, or `[::1]` with no credentials. Reject `https://*`, `0.0.0.0`, embedded userinfo (`user@`), `127.0.0.1.example.com`, and `169.254.169.254`.
- **Ephemeral port & clock:** Bind `127.0.0.1:0`, print `TWIN_READY service=<s> url=<u>`, arm an idle-exit timer, and compute `Retry-After` HTTP-dates at response time (never pre-computed).
- **RFC 9457 errors:** Return `422` (schema mismatch) or `501` (unknown route) as `application/problem+json` with `type`, `title`, `status`, `detail`, `pointer`, and `fix`.
- **Outbound isolation:** Use synthetic credentials only and assert observable outcomes (idempotency, HMAC check, zero unauthorized sends) rather than internal mock choreography.

## 3. Proof Honesty & Drift Limits

- **Twin exercised:** Require `requests_observed >= 1` for every claimed service; otherwise fail as `E2E_TWIN_UNUSED`.
- **Mandatory `no_claim`:** Every proof summary MUST carry a non-empty `no_claim` covering all 4 drift classes:
  1. Unannounced upstream schema or error-code changes.
  2. Undocumented provider prose conventions parsed by clients.
  3. Edge transport mechanics (real TLS, HTTP/2 resets, proxy timeouts, CDN chunking).
  4. Live provider/account policies (3DS/fraud scoring, hosted OAuth UI, quotas, retry timing).
- **Separate parity from smoke:** Track `contract_parity` (`sandbox-refresh`, `pact-broker`, or `spec-diff`, max age **14 days**) separately from `live_smoke`; app smoke checks never satisfy live contract parity.
