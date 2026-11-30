# Goal prompt

Paste this after `/goal` in the Antigravity App or CLI. Start from the repository root. Run `/plan` or `/grill-me` first only if you are changing the backlog or rules; the plan for each task is written by the agent.

```
/goal Work through agent/BACKLOG.md for this repository using the tco-loop-iteration, tco-gate and tco-ship skills, one task per iteration, following AGENTS.md.

Scope: spring-app/src/**, README.md, agent/**, .github/workflows/**. Nothing else.

Done when, and only when, one of these is true and recorded in agent/STATE.md:
(a) every non-human item in agent/BACKLOG.md has status done, each with a PR link and a line containing GATE PASSED in the run log; or
(b) a stop code (done, blocked, budget, regression, flaky, scope) is written under "Last stop" with the last command output and a suggested next step.

Verify with real output: ./gradlew test results and the GATE PASSED line, not your own summary. Respect max_iterations and max_hours from agent/CONFIG.md. Keep documentation changes concise and limited to what each change makes false.
```
