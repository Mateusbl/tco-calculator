# State

Only the agent writes this file.

## Current task

- ID: B0 (plus initial agent pack setup)
- Layer: infra
- Files to touch: `AGENTS.md`, `AGENT_SPEC.md`, `agent/**`, `.agents/**`, `.github/workflows/ci.yml`
- Changes: install the Antigravity agent pack, adapt default branch references from `main` to `master` (with dynamic base-ref detection in `gate.sh`), and add `.github/workflows/ci.yml` running `.agents/skills/tco-gate/scripts/gate.sh` on JDK 25 + Docker.
- Verification: GitHub Actions `CI / gate` run executing full `gate.sh` (local VM has JDK 21 and restricted outbound network).

## Last stop

(none)

## Run log

One line per finished iteration: `timestamp | id | PR link | gate result`.
