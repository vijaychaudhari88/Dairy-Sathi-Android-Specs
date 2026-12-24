#!/usr/bin/env bash
set -euo pipefail

# Deterministic zero-token guardrail: reject leftover stub/placeholder markers.
TARGET="${1:-.}"

if command -v rg >/dev/null 2>&1; then
  MATCHES=$(rg -n --hidden --glob '!.git' --glob '!scripts/check-stubs.sh' --glob '!AGENTS.md' \
    '(TODO:|FIXME:|existing code remains|placeholder implementation)' "$TARGET" || true)
else
  MATCHES=$(grep -rnE --exclude-dir=.git --exclude='check-stubs.sh' --exclude='AGENTS.md' \
    '(TODO:|FIXME:|existing code remains|placeholder implementation)' "$TARGET" || true)
fi

if [ -n "$MATCHES" ]; then
  echo "Stub markers found:"
  echo "$MATCHES"
  exit 1
fi

echo "OK: no stub markers found."
