---
name: quiz-app-development
description: Develop the LearnSpace course, quiz, student, and administrator features in this repository.
---

# Quiz app development

Use this skill for changes to the course and quiz workspace in `main`.

## Project conventions

- Spring Boot application entry point: `dz.quiz.QuizApp`.
- Main Maven module: `main/pom.xml`.
- Static app entry: `main/src/main/resources/static/app/index.html`.
- Quiz persistence uses SQLite, MyBatis XML under `main/src/main/resources/mappers/`, and quiz migrations under `main/src/main/resources/db/quiz/`.
- Keep quiz migration names unique against the host application's Flyway history.
- Follow the application's authentication and security authorities; frontend role selection and browser storage are never server authorization.
- Keep course, question, student, attempt, and note data connected to the SQLite-backed /api/quiz API; browser storage may retain only session tokens and UI session metadata, never become the source of quiz records.
- Open student signup issues a server JWT; enforce course visibility, profile ownership, and answer/question membership in the API.

## User's IDE workflow preference

The user runs builds and tests from IntelliJ IDEA. Do not run Maven builds, test suites, or other build/test commands unless the user later asks. Make code and documentation changes, inspect source as needed, and leave execution to the user's IDE. When handing off, state unverified runtime or build assumptions plainly and let the user report IDE errors for follow-up.

## Implementation guidance

- Inspect existing Java, MyBatis, security, configuration, and UI patterns before adding files.
- Keep SQL in mapper XML, use SQLite-compatible syntax, and validate ownership and answer membership on the server.
- MyBatis property-based result maps need mutable JavaBean output models with setters; use immutable records only for inputs or DTOs MyBatis does not populate.
- Avoid changing unrelated app configuration or host migration history.
- Update `main/README.MD` after implementation phases with accurate feature, migration, and IDE run guidance.

- DbConfig resolves the active SQLite path from DB_FILE, saved settings, or spring.datasource.jdbcUrl; create that file's parent directory before constructing the datasource so Flyway has a writable path. Preserve in-memory SQLite URLs.

- When editing the static app entry point, preserve the complete HTML document shell and its shared state/navigation bootstrap. Do not replace the file with a partial view or script fragment.
- Quiz UX should be sequential: require an answer to advance or submit, retain an independent 30-second per-question countdown while navigating, persist English/French/Arabic selection, and set RTL direction for Arabic. Course text follows its authored language.

- Dev administrator credentials are exposed only through `auth.username` and `auth.password` in `application-dev.yml`; use the existing dev session endpoint to authenticate and require the returned `ROLE_ADMIN` bearer token before restoring the admin UI. Keep student demo signup open.
- The Linux question seed is Flyway migration `V101__linux_question_seed.sql`; preserve 100 distinct questions at each difficulty level.

- SQLite seed SQL: avoid correlated subqueries whose ORDER BY refers to an outer alias; join distractor rows by level/category/sequence instead. If answer inserts are split into statements, stage the missing-question set first so all four options are inserted consistently.
