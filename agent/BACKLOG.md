# Backlog

Humans edit this file. The agent changes only the `status` column. Order is priority. Flags: `unit-only` = may run `gate.sh --unit-only`; `human` = agent must not start it.

| ID | Task | Layer | Deps | Flags | Status |
|---|---|---|---|---|---|
| B0 | Add `.github/workflows/ci.yml` running `.agents/skills/tco-gate/scripts/gate.sh`; confirm `agent/` and `.agents/` are committed | infra | none | | done |
| B1 | Tests for `FuelConsumptionService` (consumption lookup through `InmetroAdapter`, not-found behavior) | application | B0 | unit-only | open |
| B2 | Tests for `BuildVehicleService` (FIPE details + consumption assembled into `Vehicle`) | application | B0 | unit-only | open |
| B7 | Handle empty price history in `CalculateTcoService`: clear domain error instead of `IndexOutOfBoundsException` from `priceHistory.get(0)` | application | B0 | unit-only | open |
| B4 | `TcoController` tests with `@WebMvcTest`: valid request, validation failures, error mapping | adapter/in | B0 | | open |
| B3 | Add ArchUnit and replace the grep architecture check in `gate.sh` with real rules | test | B0 | | open |
| B5 | Tidy `CalculateTcoService` (formatting, month-index loop), behavior unchanged, existing tests stay green | application | B1, B2, B7 | | open |
| B6 | Choose and implement a deploy target | infra | B0 | human | open |
