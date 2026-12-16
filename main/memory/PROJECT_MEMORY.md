# Project memory

- Quiz app workflow: user prefers running builds and tests from IntelliJ IDEA. Do not invoke builds or tests unless explicitly asked; leave runtime verification to the IDE and follow up on reported IDE errors.
- SQLite startup: `DbConfig` creates the parent directory for the effective database path (`DB_FILE`, saved config, or configured JDBC URL) before constructing the datasource; leave in-memory URLs alone.
- Quiz admin sign-in uses `auth.username` and `auth.password` from `application-dev.yml` through the existing dev session endpoint. Student demo account creation stays open; admin UI restoration requires a valid server-issued `ROLE_ADMIN` token in session storage.
- LearnSpace course, question, profile, note, and attempt data must come from the SQLite-backed `/api/quiz` API; avoid reintroducing browser-local sample data as an app data source. Open student signup obtains a server-issued student bearer token. Keep quiz authorization and answer/courses ownership checks on the server.
- MyBatis result models must be mutable JavaBeans with setters when mapped through property-based result maps; immutable records trigger `There is no setter for property named ...`.
- LearnSpace UX: quiz questions are presented one at a time; require a selected answer before advancing/submitting, keep a per-question 30-second countdown that pauses while navigating, and persist the selected UI language (English/French/Arabic) with RTL direction for Arabic.

- SQLite seed queries: avoid referencing an outer alias inside a correlated subquery ORDER BY on SQLite; join the related seed rows instead and stage missing-answer questions before inserting their answer options.
- Quiz database policy (2026-12-16): keep Flyway quiz migrations focused on data seeding/transformation. Add new SQLite
  tables/columns through an idempotent startup schema initializer using `@PostConstruct`; check `sqlite_master`/
  `PRAGMA table_info` before DDL and skip anything already present. When the initializer relies on Flyway-created
  baseline tables, annotate it with `@DependsOnDatabaseInitialization`. Do not add `ALTER TABLE ... ADD COLUMN` to a
  rerunnable SQLite SQL migration, since SQLite has no `ADD COLUMN IF NOT EXISTS` form. Never drop an existing quiz
  table to rerun a migration.
- The current LearnSpace quiz ERD is documented in `main/docs/quiz-erd.md`; update it when quiz entities or
  relationships change.
