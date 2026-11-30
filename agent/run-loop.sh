#!/usr/bin/env bash
# Optional outer loop: one fresh Antigravity CLI session per backlog item, so context stays small
# and the iteration/time caps are enforced here instead of relying on the agent alone.
# Antigravity goal mode has no built-in cap. Run from the repository root.
#
# NOTE: `agy -p "/goal ..."` for headless goals comes from third-party docs, not Google's CLI page.
# Try one goal interactively first (see agent/GOAL.md), then try this.
set -euo pipefail

MAX_ITER="${MAX_ITER:-25}"
MAX_SECONDS="${MAX_SECONDS:-14400}"       # 4 hours
PER_TASK_SECONDS="${PER_TASK_SECONDS:-2400}"  # 40 minutes
START=$(date +%s)

for i in $(seq 1 "$MAX_ITER"); do
  if [ $(( $(date +%s) - START )) -ge "$MAX_SECONDS" ]; then
    echo "run-loop: time budget reached" >&2; exit 0
  fi
  if grep -qE '^STOP\((done|blocked|budget|regression|flaky|scope)\)' agent/STATE.md; then
    echo "run-loop: agent stopped, see agent/STATE.md" >&2; exit 0
  fi
  echo "run-loop: iteration $i"
  timeout "$PER_TASK_SECONDS" agy -p "/goal Complete exactly ONE open, non-human item from agent/BACKLOG.md using the tco-loop-iteration, tco-gate and tco-ship skills and AGENTS.md. Done when the item is marked done with a PR link and a GATE PASSED line in agent/STATE.md, or a stop code is written there as 'STOP(<code>)' on its own line." \
    || echo "run-loop: iteration $i ended non-zero or timed out" >&2
done
