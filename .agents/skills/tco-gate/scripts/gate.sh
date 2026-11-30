#!/usr/bin/env bash
# TCO Calculator gate: compile, test, architecture and diff checks.
# Run from anywhere inside the repository.
set -euo pipefail

usage() {
  cat <<'EOF'
Usage: gate.sh [--unit-only] [--help]

  (no flag)    run the full gate, including tests that need a container runtime
  --unit-only  run only tests under domain, application and adapter packages
               (skips TcoCalculatorApplicationTests, which needs Postgres via Testcontainers)

Steps: compile -> test -> architecture check -> test-change check -> diff hygiene.
Exit code 0 and the line "GATE PASSED" mean success.
EOF
}

UNIT_ONLY=0
for arg in "$@"; do
  case "$arg" in
    --unit-only) UNIT_ONLY=1 ;;
    --help|-h) usage; exit 0 ;;
    *) echo "unknown argument: $arg" >&2; usage >&2; exit 2 ;;
  esac
done

ROOT="$(git rev-parse --show-toplevel)"
APP="$ROOT/spring-app"
SRC="$APP/src/main/java/com/mateus/tcocalculator"
fail() { echo "GATE FAILED at step: $1" >&2; exit 1; }

echo "== 1/5 compile"
(cd "$APP" && ./gradlew --console=plain compileJava compileTestJava) || fail "compile"

echo "== 2/5 test"
if [ "$UNIT_ONLY" -eq 1 ]; then
  (cd "$APP" && ./gradlew --console=plain test \
    --tests 'com.mateus.tcocalculator.domain.*' \
    --tests 'com.mateus.tcocalculator.application.*' \
    --tests 'com.mateus.tcocalculator.adapter.*') || fail "test (unit-only)"
else
  (cd "$APP" && ./gradlew --console=plain test) || fail "test"
fi

echo "== 3/5 architecture"
if grep -rnE '^import (org\.springframework|jakarta\.persistence|com\.mateus\.tcocalculator\.(adapter|application|config))' \
     "$SRC/domain" --include='*.java'; then
  fail "architecture: domain imports framework or outer layers"
fi
if [ -d "$SRC/adapter/in" ] && grep -rn '^import com\.mateus\.tcocalculator\.adapter\.out' \
     "$SRC/adapter/in" --include='*.java'; then
  fail "architecture: adapter/in imports adapter/out"
fi

echo "== 4/5 tests changed with code"
BASE_REF=""
if [ -n "${GITHUB_BASE_REF:-}" ] && git rev-parse --verify --quiet "origin/${GITHUB_BASE_REF}" >/dev/null; then
  BASE_REF="origin/${GITHUB_BASE_REF}"
elif BASE_REF="$(git symbolic-ref --quiet --short refs/remotes/origin/HEAD 2>/dev/null)" && [ -n "$BASE_REF" ]; then
  :
elif git rev-parse --verify --quiet origin/master >/dev/null; then
  BASE_REF="origin/master"
elif git rev-parse --verify --quiet origin/main >/dev/null; then
  BASE_REF="origin/main"
else
  BASE_REF="HEAD"
fi
MERGE_BASE="$(git merge-base "$BASE_REF" HEAD 2>/dev/null || echo "$BASE_REF")"
CHANGED="$( { git diff --name-only "$MERGE_BASE" 2>/dev/null || git diff --name-only HEAD; \
              git ls-files --others --exclude-standard; } | sort -u )"
if echo "$CHANGED" | grep -q 'src/main/java/.*\.java$'; then
  echo "$CHANGED" | grep -q 'src/test/java/.*\.java$' || fail "no test file changed alongside production code"
fi

echo "== 5/5 diff hygiene"
git diff --check || fail "git diff --check"
while IFS= read -r f; do
  [ -f "$ROOT/$f" ] || continue
  size=$(wc -c < "$ROOT/$f")
  [ "$size" -le 1048576 ] || fail "file over 1 MB: $f"
done <<< "$CHANGED"

echo "GATE PASSED"
