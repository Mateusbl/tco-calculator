---
name: tco-loop-iteration
description: Runs one autonomous backlog task for the TCO Calculator, from picking an item to a verified green change. Use when working through agent/BACKLOG.md, starting a goal run, or resuming after a stop.
---

# One iteration

Do exactly one backlog item per iteration. Read `agent/STATE.md` first: it tells you whether a task is already in progress.

## Steps

1. **Sync.** `git fetch origin`, branch from the latest `origin/master` as `agent/<id>-<slug>`. Read `agent/BACKLOG.md` and `agent/CONFIG.md`.
2. **Budget check.** Count iterations and elapsed time from the run log in `STATE.md`. If a limit in `CONFIG.md` is reached, write `STOP(budget)` and end the run. There is no external cap, so this check is your only guard.
3. **Pick.** Highest-priority open item whose dependencies are done. None left: write `STOP(done)`.
4. **Plan.** Write 5-10 lines to `STATE.md`: files to touch, the test to write first, layers affected. If it touches more than about 6 files or more than 2 layers, split it into new backlog items and pick again.
5. **Red.** Write the failing test. Run it with `./gradlew test --tests <ClassName>` from `spring-app/`. It must fail on an assertion.
6. **Green.** Smallest change that passes. No unrelated refactors or formatting.
7. **Gate.** Run the `tco-gate` skill. On failure, fix and rerun, at most 3 attempts per task, then write `STOP(blocked)` with the last output.
8. **Self-review.** Read your own diff against `AGENTS.md` hard rules and the layer rules. Fix and rerun the gate if anything is off.
9. **Ship.** Follow the `tco-ship` skill.
10. **Record.** Mark the item done in `BACKLOG.md`, append one line to the run log in `STATE.md` (id, PR link, gate result), clear the current-task section.

## Stop codes

Write one of these to `STATE.md` with the last command output and a suggested next step, then end without merging anything half-done:

| Code | When |
|---|---|
| `done` | Backlog empty |
| `blocked` | 3 failed gate attempts on one task |
| `budget` | Iteration or time limit from `CONFIG.md` |
| `regression` | A previously green test is red on `master` after a merge |
| `flaky` | Same code passes and fails; open an issue note and stop |
| `scope` | Needs a human decision (new API or secret, deploy target, destructive migration) |

## Decision tree

- Task needs a container runtime but none is available and the item is not flagged `unit-only`: `STOP(blocked)`, do not skip the test.
- Test fails for an unrelated pre-existing reason: stop with `regression` if it passed on `master` before; otherwise record it as a new backlog item and continue.
- Item is ambiguous: take the most reasonable reading, record it in the plan, continue. Stop only for the `scope` cases above.
