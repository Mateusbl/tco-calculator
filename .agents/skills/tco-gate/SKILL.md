---
name: tco-gate
description: Verifies a TCO Calculator change by compiling, running tests, and checking hexagonal boundaries and diff hygiene. Use after every code change and before committing, pushing, or opening a pull request.
---

# Gate

Run the script from the repository root. Do not read its source: run `scripts/gate.sh --help` once, then use it.

```
.agents/skills/tco-gate/scripts/gate.sh            # full gate
.agents/skills/tco-gate/scripts/gate.sh --unit-only # skips tests that need a container runtime
```

Use `--unit-only` only for backlog items flagged `unit-only`. For everything else run the full gate; if it cannot run because no container runtime is available, that is `STOP(blocked)`, not a reason to skip.

## What it checks, in order

1. `./gradlew compileJava compileTestJava`
2. `./gradlew test`
3. Hexagonal boundaries: no framework or adapter imports in `domain/`, no `adapter/out` imports in `adapter/in`
4. If any production Java file changed, at least one test file changed in the same diff
5. `git diff --check`, and no changed file over 1 MB

The first failure stops the script with a non-zero exit code and prints which step failed. A pass prints `GATE PASSED`. Paste that line and the test summary into `STATE.md`.

## When it fails

Read the failing output, fix the cause in code, rerun. Never edit the script, weaken a test, or skip a step to get a pass.
