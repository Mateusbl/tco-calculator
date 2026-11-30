---
trigger: glob
globs: "**/domain/**/*.java, **/application/**/*.java, **/adapter/**/*.java, **/config/*.java"
description: "Hexagonal architecture boundaries for the TCO Calculator: what each layer may import."
---

# Layer boundaries

- `domain/` is pure Java. It must not import `org.springframework.*`, `jakarta.persistence.*`, or anything from `application`, `adapter`, or `config`.
- Everything external (HTTP, PDF, database, static tables) is a port in `domain/port/out`; the implementation lives in `adapter/out/<name>`.
- Use cases are ports in `domain/port/in`, implemented in `application/service`. Services depend on ports only, never on adapters.
- `adapter/in` calls use-case ports. It never imports `adapter/out`.
- Wiring happens only in `config/BeanConfig.java`.
- Money, consumption and rates are `BigDecimal`. No static mutable state. Constructor injection only.
- A new external dependency means: new out-port, new adapter package, new fixture-based test. If it also needs an API key or a new service, stop and ask a human.
