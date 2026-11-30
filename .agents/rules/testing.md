---
trigger: glob
globs: "**/src/test/**/*.java"
description: "Test conventions for the TCO Calculator: JUnit 5, AssertJ, Mockito, fixtures, Testcontainers."
---

# Test conventions

- JUnit 5 + AssertJ assertions + Mockito for ports. Mirror the main package path.
- Unit-test services with mocked ports; unit-test calculators with plain inputs. No Spring context unless the test is about wiring or persistence.
- Web layer: `@WebMvcTest` with the use-case port mocked.
- HTTP and PDF parsing: recorded fixtures in `src/test/resources`. Never hit live FIPE or gov.br.
- Only tests that need Postgres use Testcontainers (`TestcontainersConfiguration`). Everything else must run without a container runtime.
- Red first: run the new test and confirm it fails on an assertion, not on a compile error from something unrelated.
- A bug fix starts with a test that reproduces the bug.
