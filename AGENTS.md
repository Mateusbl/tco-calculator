# TCO Calculator

Vehicle total-cost-of-ownership calculator. Java 25, Spring Boot 4.1.0, Gradle Kotlin DSL, hexagonal architecture, TDD. Everything Gradle lives in `spring-app/`; run `./gradlew` from there.

Layout under `spring-app/src/main/java/com/mateus/tcocalculator/`: `domain/` (pure Java + ports), `application/service/`, `adapter/in/web/`, `adapter/out/{fipe,inmetro,ipva,licensing,persistence}/`, `config/`. Tests mirror this tree under `src/test/java`.

## Hard rules (always apply)

- Never push to `master`, never force-push, never rewrite history. Work only on branches named `agent/<backlog-id>-<slug>`.
- Never edit an existing file in `db/migration/`. Schema changes are new `V<n>__*.sql` files.
- Never delete, skip, or weaken a test to get green. A failing test is fixed in code or reported as blocked.
- Never add credentials or read secrets. Environment-specific values go in Spring profiles or env vars.
- Tests never call live FIPE or gov.br. Use fixtures in `src/test/resources`.
- Do not touch `LICENSE`, `.devcontainer/`, or the Gradle wrapper.
- Test first: no production code without a test that failed before it.
- README describes only what is true on the current branch, never planned features.

## Autonomous loop

State is in files, not memory: `agent/BACKLOG.md` (work), `agent/STATE.md` (current task, run log, stop reason), `agent/CONFIG.md` (budgets, merge policy). Only the agent writes `STATE.md`.

- Procedure for one task: skill `tco-loop-iteration`.
- Verification: skill `tco-gate` (run its script, do not reimplement it).
- Branch, commit, PR, merge: skill `tco-ship`.
- Start a run with the prompt in `agent/GOAL.md`.

Stop immediately and write the reason to `agent/STATE.md` when: the backlog is empty, the same task fails the gate 3 times, a budget in `CONFIG.md` is hit, a merged change turns `master` red, a test flips between pass and fail on identical code, or a task needs a human decision (new external API, new secret, deploy target, destructive schema change).
