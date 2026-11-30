---
trigger: glob
globs: "**/db/migration/*.sql, **/persistence/*.java"
description: "Flyway migration and JPA persistence rules: never edit applied migrations, ddl-auto is validate."
---

# Migrations and persistence

- Never edit an existing `V<n>__*.sql`. Add the next version number instead.
- `spring.jpa.hibernate.ddl-auto=validate`: entity changes must have a matching migration or the app will not start.
- No destructive migration (drop or truncate) without a human decision. Stop with reason `scope`.
- Any change here is merged manually, never auto-merged, regardless of `CONFIG.md`.
