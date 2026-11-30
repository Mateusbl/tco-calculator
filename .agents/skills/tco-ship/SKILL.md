---
name: tco-ship
description: Commits, pushes, opens a pull request and merges a verified TCO Calculator change according to the merge policy. Use only after the tco-gate skill has printed GATE PASSED.
---

# Ship

Precondition: `GATE PASSED` for the current diff. If you changed anything after it, rerun the gate.

1. **Commit** on the `agent/<id>-<slug>` branch. Subject: imperative, under 72 characters. Body: what and why. One concern per commit.
2. **Push** the branch. Never push to `master`, never force-push.
3. **Open a PR** with `gh pr create`. Title is the backlog item. Body: the plan from `STATE.md`, the test added, the gate summary, files touched.
4. **Wait for CI** (`gh pr checks --watch`). If CI is red while the local gate was green, treat it as a failed attempt and return to the iteration's gate-and-fix step.
5. **Merge** according to `merge_policy` in `agent/CONFIG.md`:
   - `manual`: stop here with the PR open and record the link. Continue to the next item only if it does not depend on this one.
   - `auto-squash`: `gh pr merge --squash` only when CI is green, the diff is under 400 lines, and every changed path is allowed (see below).

## Always manual, whatever the policy

- anything under `domain/` that changes calculation results (`DepreciationCalculator`, `FuelCostCalculator`, `TcoResult`)
- anything under `db/migration/` or `adapter/out/persistence/`
- changes to `.github/workflows/`, `AGENTS.md`, `.agents/`

## Allowed paths

`spring-app/src/**`, `spring-app/build.gradle.kts` (dependency additions only), new files in `db/migration/`, `README.md`, `agent/**`, `.github/workflows/**`. Anything else is `STOP(scope)`.

## README

Update only the sentences a change makes false (status, which classes have tests). Describe the current state, never plans.

## Deploy

There is no deploy target in the repo. Shipping means merged to `master`. Do not invent a target.
