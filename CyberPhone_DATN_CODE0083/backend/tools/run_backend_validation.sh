#!/usr/bin/env bash
set -euo pipefail
MODE="${1:-Build}"
BACKEND="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
case "$MODE" in Build|Preflight|Start) ;; *) echo 'Usage: run_backend_validation.sh Build|Preflight|Start' >&2; exit 2;; esac
if [[ "$MODE" == 'Preflight' || "$MODE" == 'Start' ]]; then
  TMP_CLASSES="$(mktemp -d)"
  trap 'rm -rf "$TMP_CLASSES"' EXIT
  javac -encoding UTF-8 -d "$TMP_CLASSES" \
    "$BACKEND/src/main/java/cyberphone/com/config/TrustedRsaPemLoader.java" \
    "$BACKEND/src/main/java/cyberphone/com/ops/BackendEnvironmentPreflight.java"
  java -cp "$TMP_CLASSES" cyberphone.com.ops.BackendEnvironmentPreflight
fi
if [[ "$MODE" == 'Build' ]]; then
  (cd "$BACKEND" && mvn -B -ntp clean verify)
elif [[ "$MODE" == 'Start' ]]; then
  (cd "$BACKEND" && mvn -B -ntp spring-boot:run)
fi
