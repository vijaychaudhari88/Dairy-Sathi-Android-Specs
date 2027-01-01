#!/usr/bin/env bash
set -euo pipefail

# Executable verification helper for Dairy Sathi (single-process Gradle safe).
# Evidence survives cleanup in .verify-evidence/<RUN_ID>/.

REPO_ROOT="$(cd "$(dirname "$0")/../../../.." && pwd)"
cd "$REPO_ROOT"

RUN_ID="${VERIFY_RUN_ID:-$(date +%Y%m%d-%H%M%S)}"
EVIDENCE_DIR="$REPO_ROOT/.verify-evidence/$RUN_ID"
SCRATCH_DIR="${TMPDIR:-$REPO_ROOT/.verify-scratch}/dairy-sathi-verify-$RUN_ID"

cmd="${1:-help}"
shift || true

ensure_dirs() {
  mkdir -p "$EVIDENCE_DIR" "$SCRATCH_DIR"
}

check_anti_drift() {
  local hits
  hits="$(find "$REPO_ROOT" -maxdepth 2 \( -name 'package.json' -o -name 'vite.config.*' -o -name 'app.json' -o -name 'workbox-config.*' \) 2>/dev/null || true)"
  if [ -n "$hits" ]; then
    echo "ANTI_DRIFT=FAIL"
    echo "$hits"
    return 1
  fi
  echo "ANTI_DRIFT=PASS (zero PWA/React/Vite/Expo root markers)"
}

case "$cmd" in
  doctor)
    echo "=== verify-dairy-sathi doctor (read-only) ==="
    echo "REPO_ROOT=$REPO_ROOT"
    echo "RUN_ID=$RUN_ID"
    echo "EVIDENCE_DIR=$EVIDENCE_DIR"
    for f in gradlew app/build.gradle.kts CONSTRAINTS.md docs/agents/GLOSSARY.md scripts/check-stubs.sh scripts/check-strings-parity.py; do
      [ -f "$REPO_ROOT/$f" ] || { echo "MISSING=$f"; exit 1; }
    done
    for t in adev python3 git; do
      command -v "$t" >/dev/null 2>&1 || { echo "MISSING_TOOL=$t"; exit 1; }
      echo "TOOL=$t:$(command -v "$t")"
    done
    if command -v adb >/dev/null 2>&1; then
      echo "ADB=PRESENT (do NOT invoke unless user explicitly asks — AntiGem rule)"
    fi
    echo "SCHEMAS=$(find app/schemas -name '*.json' 2>/dev/null | wc -l) JSON files"
    echo "GIT_BRANCH=$(git rev-parse --abbrev-ref HEAD)"
    check_anti_drift
    echo "DOCTOR=PASS"
    ;;

  guardrails)
    ensure_dirs
    LOG="$EVIDENCE_DIR/guardrails.log"
    {
      echo "=== Dairy Sathi static guardrails ($RUN_ID) ==="
      echo "--- check-stubs.sh ---"
      bash scripts/check-stubs.sh app/src/main
      echo "--- check-strings-parity.py ---"
      python3 scripts/check-strings-parity.py
      echo "--- ui/ color-drift gate ---"
      if command -v rg >/dev/null 2>&1; then
        HITS=$(rg -n 'Color\(0x|Color\.White|Color\.Black' app/src/main/java/com/vghost/dairysathiapp/ui/ --glob '!**/theme/Color.kt' || true)
      else
        HITS=$(grep -rnE 'Color\(0x|Color\.White|Color\.Black' app/src/main/java/com/vghost/dairysathiapp/ui/ --exclude='Color.kt' || true)
      fi
      if [ -n "$HITS" ]; then
        echo "COLOR_DRIFT=FAIL"
        echo "$HITS"
        exit 1
      fi
      echo "COLOR_DRIFT=PASS (0 hits outside theme/Color.kt)"
      check_anti_drift
      echo "GUARDRAILS=PASS"
    } 2>&1 | tee "$LOG"
    echo "EVIDENCE=$LOG"
    ;;

  drive-kb)
    ensure_dirs
    LOG="$EVIDENCE_DIR/kb-tests.log"
    echo "=== Python KB/tooling tests ($RUN_ID) ===" | tee "$LOG"
    python3 -m unittest discover -s tests -v 2>&1 | tee -a "$LOG"
    echo "EVIDENCE=$LOG"
    ;;

  drive-test)
    ensure_dirs
    FILTER="${1:-}"
    [ -n "$FILTER" ] || { echo "Usage: verify.sh drive-test <test.class.or.pattern>"; exit 2; }
    SLUG="$(echo "$FILTER" | tr -cs 'A-Za-z0-9._-' '_')"
    LOG="$EVIDENCE_DIR/test-${SLUG}.log"
    echo "=== Single-process Gradle test: $FILTER ($RUN_ID) ===" | tee "$LOG"
    adev ./gradlew testDebugUnitTest --tests "$FILTER" --no-daemon 2>&1 | tee -a "$LOG"
    echo "EVIDENCE=$LOG"
    ;;

  drive-all)
    ensure_dirs
    MERGE_FLAG=""
    if [ "${1:-}" = "--merge" ]; then
      MERGE_FLAG="--rerun-tasks"
    fi
    TEST_LOG="$EVIDENCE_DIR/test-debug-unit.log"
    BUILD_LOG="$EVIDENCE_DIR/assemble-debug.log"
    echo "=== Full testDebugUnitTest $MERGE_FLAG ($RUN_ID) ===" | tee "$TEST_LOG"
    adev ./gradlew testDebugUnitTest $MERGE_FLAG --no-daemon 2>&1 | tee -a "$TEST_LOG"
    echo "=== assembleDebug ($RUN_ID) ===" | tee "$BUILD_LOG"
    adev ./gradlew assembleDebug --no-daemon 2>&1 | tee -a "$BUILD_LOG"
    APK="app/build/outputs/apk/debug/app-debug.apk"
    if [ -f "$APK" ]; then
      ls -lh "$APK" | tee -a "$BUILD_LOG"
      sha256sum "$APK" | tee -a "$BUILD_LOG"
    fi
    echo "EVIDENCE=$EVIDENCE_DIR"
    ;;

  cleanup)
    if [ -d "$SCRATCH_DIR" ]; then
      rm -rf "$SCRATCH_DIR"
      echo "CLEANED=$SCRATCH_DIR"
    else
      echo "CLEANED=nothing_to_remove ($SCRATCH_DIR)"
    fi
    if [ -d "$EVIDENCE_DIR" ]; then
      echo "EVIDENCE_PRESERVED=$EVIDENCE_DIR ($(ls -1 "$EVIDENCE_DIR" | wc -l) files)"
    else
      echo "EVIDENCE_PRESERVED=none"
    fi
    ;;

  *)
    cat <<'USAGE'
Usage: .agents/skills/verify-dairy-sathi/helpers/verify.sh <command> [args]
  doctor                 Read-only repo/tool/anti-drift health check
  guardrails             Static stubs, strings parity, ui/ color-drift, anti-drift
  drive-kb               Run Python KB/tooling tests (tests/)
  drive-test <pattern>   Run single-process Gradle unit/Robolectric test filter
  drive-all [--merge]    Sequential testDebugUnitTest (--rerun-tasks if --merge) + assembleDebug
  cleanup                Remove $SCRATCH_DIR scratch state; preserve .verify-evidence/<RUN_ID>/
Env: VERIFY_RUN_ID=<id>  Reuse one evidence folder across doctor -> drive -> cleanup
USAGE
    exit 2
    ;;
esac
