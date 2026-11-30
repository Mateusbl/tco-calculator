# TCO Calculator: Antigravity Loop Agent Spec (v2)

Replaces the tool-neutral v1. Same loop (pick one task, test first, implement, gate, ship), now laid out the way Google's Antigravity docs recommend. Everything operative lives in the files listed below; this document only explains the design.

## Loop

```
sync -> budget check -> pick -> plan -> red test -> green -> gate -> self-review -> ship -> record -> repeat
```

Stops on: `done`, `blocked` (3 failed gate attempts), `budget`, `regression`, `flaky`, `scope` (human decision needed). The stop code and last output go to `agent/STATE.md`.

## How each part maps to Antigravity

| Need | Antigravity feature | File | Why this choice |
|---|---|---|---|
| Always-true project facts and hard rules | `AGENTS.md` (always on, no frontmatter) | `AGENTS.md` | Docs: rules are for constraints and invariants. Kept to about 2 KB because always-on content shares a 20,000-token budget and each file is capped at 24 KB. |
| Layer, test and migration conventions | Workspace rules, `trigger: glob` | `.agents/rules/*.md` | Loaded only when the agent touches matching files, so they cost nothing the rest of the time. `rules/` stays flat; frontmatter is validated because invalid frontmatter makes a rule silently vanish. |
| The multi-step procedures | Skills | `.agents/skills/tco-loop-iteration`, `tco-gate`, `tco-ship` | Docs: skills are for multi-step workflows. Agent sees only name and description each turn and loads the body on demand. One focused skill per job, third-person descriptions with trigger keywords. |
| Verification | Script inside a skill, run with `--help` first | `.agents/skills/tco-gate/scripts/gate.sh` | Docs: treat scripts as black boxes so the agent does not read their source. Docs also say to give the agent a local check and have it rerun after every change. |
| Persistent loop | `/goal` | `agent/GOAL.md` | Goal mode blocks premature stops and forces an audit against real output. Goal text names the evidence (test results, `GATE PASSED`) and the scope, as the docs advise. |
| State across turns and sessions | Plain files | `agent/STATE.md`, `BACKLOG.md`, `CONFIG.md` | Survives `/compact`, new conversations and tool switches. |

Not used: legacy workflows (`.agents/workflows/`). One third-party source says they stopped working on 19 Oct 2026, and Google points to skills as the replacement, so the loop is built from skills. I could not confirm that date on Google's own pages.

## Things the docs say that shape the design

- **Goal mode has no iteration, time or token cap.** Caps are therefore enforced by the agent (`tco-loop-iteration` step 2, values in `agent/CONFIG.md`) and optionally by `agent/run-loop.sh`, which starts a fresh session per task and enforces time limits itself.
- **Approvals still apply in goal mode.** An unattended run stalls on the first prompt. For a hands-off run, set the CLI to `auto` mode, or set `toolPermission` to `proceed-in-sandbox` with `"enableTerminalSandbox": true` in `~/.gemini/antigravity-cli/settings.json`. `strict` overrides `auto`, so do not use it. Git push and `gh` need network, which the sandbox may treat as outside-sandbox and prompt for; Testcontainers may need the container socket. Check both on a first supervised run.
- **One active goal per conversation**, and a new `/goal` silently cancels the old one. Finish or cancel before starting another.
- **Context hygiene:** use `@` file references for exact scope, `/compact` between backlog items, `/rewind` after a change that breaks the build, `/fork` for speculative approaches.
- **Plan first for backlog changes:** `/plan` or `/grill-me`, then hand the agreed plan to `/goal`.
- Do not put `.agents/` in `.gitignore`; Antigravity will not index it. Use `.git/info/exclude` if you want it local.

## Autonomy and merge policy

Default `merge_policy: manual`: the agent stops at a green PR. Switch to `auto-squash` in `CONFIG.md` after one observed clean run. Calculation logic, migrations and persistence code, and changes to `AGENTS.md`, `.agents/` or workflows always stay manual. "Ships" means merged to `master`; there is no deploy target in the repo yet (B6, needs a human).

## Differences from v1

- Numeric coverage check dropped. The build disables JaCoCo XML output, so there is nothing reliable to parse. Replaced by "a test file must change whenever production code changes".
- Unit-only mode runs `domain`, `application` and `adapter` test packages, which skips only `TcoCalculatorApplicationTests`, the one class that needs Testcontainers.
- Attribution trailers and `CLAUDE.md` references removed.

## Setup

1. Copy the pack contents into the repository root, commit them on a branch and merge them. Do not leave them uncommitted, because the loop branches from `origin/master`.
2. Run `B0` once under supervision so CI exists before the agent starts merging.
3. Start with `/goal` from `agent/GOAL.md`. Try `run-loop.sh` only after one interactive goal behaves.
