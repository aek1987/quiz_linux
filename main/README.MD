# Interactive Course & Quiz Management Application

## Current implementation

The workspace in `main/src/main/resources/static/app/index.html` provides a responsive student and administrator
interface backed by the SQLite quiz API. Courses, questions, student profiles, quiz attempts, and notes are loaded from
and saved to the database. Students create an account and sign in with a username and password; the server issues a
student session token for API access.

Students sign in at `/home` with a username and password; returning to that account restores the saved profile and
progress. Professors use the separate `/admin` sign-in with credentials configured for the dev profile in
`main/src/main/resources/application-dev.yml`. The shared `/login` flow routes users by server-issued authorities.
LearnSpace uses server-issued bearer tokens; the API remains the source of truth for roles and learning records. Student
quiz attempts are stored independently in SQLite and remain visible in the student's history on later sign-ins. Students
can retake labs; each attempt is kept, and the dashboard groups results by day and shows that day's best mark and
attempt count. Quiz answers are validated against the selected course, level, lab, question, and answer records before
an attempt is stored.

Professor access has its own login at `/admin` and opens the management dashboard at `/admin/dashboard`. The dashboard route checks the server session cookie for `ROLE_ADMIN`; admin APIs also enforce the role. Student access stays at `/home`; admin sessions are redirected out of the student workspace and student sessions cannot access admin-only quiz APIs.

The `/login` page includes student account creation. In course management, administrators can add labs, place questions
in a lab, and activate or deactivate labs. Lab 1 is always active; every other lab starts locked and becomes available
to students after an administrator activates it. The question bank applies search, course, and difficulty filters before
pagination; page size and previous/next controls operate on the filtered result set.

Each completed lab displays standings based on the student's best result: mark percentage sorts first and
server-recorded completion time breaks ties. The first, second, and third places receive Gold, Silver, and Bronze
medals. Attempts are timed from the server-created start record through final submission.

Administrators can open **Student simulation** from the sidebar to create ten database-backed test accounts and
completed attempts for a published course, active lab, and difficulty. The standings show all ten generated users;
each account uses the displayed shared test password. **Reset simulated student data** removes only the selected run's
accounts, credentials, attempts, and answers. Simulation metadata is created by `QuizSchemaInitializer`, keeping schema
changes out of Flyway data migrations. Student registration reserves the simulation username prefix.

Administrators can open **Results** from the sidebar to review completed quiz attempts ordered from best score to lowest
(mark percentage descending, positive server-recorded completion time ascending, then most recent completion). The page
filters attempts via `GET /api/quiz/attempts` using optional `courseId`, `labId`, and `sort=best` query parameters, and
auto-refreshes every 30 seconds after the previous server response finishes (with a manual **Refresh** button and live status
indicator).

Administrators can open **Database** from the sidebar to inspect active SQLite database metadata (`GET /api/quiz/database/info`),
download a consistent SQLite snapshot (`GET /api/quiz/database/download` using `VACUUM main INTO` with checkpoint + copy fallback),
or upload a replacement `.sqlite`, `.db`, or `.sqlite3` file (`POST /api/quiz/database/upload`, up to `100MB`). Uploaded files are
verified (SQLite magic header, `PRAGMA quick_check`, and required `quiz_*` tables) before a timestamped `.bak-*.sqlite` backup of
the current database is created, `ReloadableDataSource` drains and closes the active HikariCP pool to release SQLite file locks,
stale `-wal`/`-shm`/`-journal` sidecars are removed, the replacement file is moved into place, a fresh HikariCP pool is reconnected,
and `QuizSchemaInitializer` ensures additive schema objects are present.

## Database and migrations

- `V100__quiz_schema.sql` creates the SQLite quiz tables.
- `V101__linux_question_seed.sql` seeds the Linux System Administration course with 100 distinct questions at each of Beginner, Intermediate, and Advanced levels, including answer choices and explanations.
- `V105__labs_activation_and_competition.sql` seeds 12 additional Linux questions. `QuizSchemaInitializer` creates
  missing quiz-lab schema, adds absent SQLite columns once at startup, seeds Lab 1 through Lab 6, and backfills existing
  lab references and attempt durations.
- `V106__linux_bootcamp_daily_courses.sql` creates five separate, day-ordered courses from
  `../Linux_Bootcamp_5_Days_Instructor.md` and seeds eight French questions per day across Beginner, Intermediate, and
  Advanced levels. Questions use commands from the instructor guide and enter each course's active Lab 1.
- The course API sorts `Day 1:` through `Day 5:` courses in that order before the other courses.
- At startup, `DbConfig` resolves the active database path from `DB_FILE`, saved settings, or `spring.datasource.jdbcUrl`, then creates its parent directory before returning the datasource. Flyway can then initialize the database. In-memory SQLite URLs are left unchanged.
- MyBatis statements are in `main/src/main/resources/mappers/QuizMapper.xml`; Java quiz API code is in
  `main/src/main/java/dz/quiz/quiz/`.
- Quiz models populated by MyBatis result maps are mutable JavaBeans with setters; keep immutable records for API input/result DTOs only where MyBatis does not populate them.

The static app no longer uses seeded browser data as its course or activity source. Existing browser account metadata is used only to restore the selected UI session; all learning records come from the API.

The quiz experience presents one question at a time and requires an answer before moving forward or submitting. Each question has its own 30-second countdown that pauses when navigating away. The language selector supports English, French, and Arabic (including right-to-left layout); course and question content remains in the language in which it was authored.

## Open in IntelliJ IDEA

Open the repository in IntelliJ IDEA, import `main/pom.xml` as a Maven project, and select the existing `BrgRendApp` Spring Boot run configuration. Use the IDE Run button, then open `/app/index.html` on the configured local server.

The user runs builds and tests from IntelliJ IDEA. Do not run build or test commands from the agent unless asked; leave verification to the IDE.

## Change history

- 2026-12-08 — Restored the complete app document shell, added dev-profile administrator sign-in, and added startup SQLite directory creation.
- 2026-12-08 — Added the Linux System Administration Flyway seed with 100 questions per difficulty level.

- 2026-12-08 — Fixed the Linux seed migration's SQLite distractor lookup to use joins and insert four answers for each seeded question.
- 2026-12-08 — Connected student signup, admin/student session restoration, course and question management, profiles, notes, history, and quiz submissions to the SQLite-backed quiz API. Added student JWT resolution and server-side quiz answer validation; no build or test was run per the IDE workflow preference.
- 2026-12-16 — Added admin-controlled labs, Lab 1 default activation, per-lab question assignment, Apache and backup
  labs, and Gold/Silver/Bronze standings ordered by mark and server-recorded completion time.
- 2026-12-20 — Added admin-only SQLite database download and validated upload/replacement endpoints (`/api/quiz/database/**`)
  with automatic `.bak-*.sqlite` safety backup, multipart upload limits (`100MB`), and the **Database** admin view in `lab-quiz.js`.
- 2026-12-20 — Added `ReloadableDataSource` so database upload/replacement drains active connections, closes the HikariCP pool
  to release SQLite OS file locks, deletes stale `-wal`/`-shm`/`-journal` sidecars, swaps the file, and reconnects a fresh pool
  for Spring and MyBatis.
- 2026-12-20 — Enabled updating usernames (`login`), display names, emails, and levels for students and display names/emails/levels
  for administrators in **Student accounts** (`PUT /api/quiz/students/{id}`) and **Your profile** (`PUT /api/quiz/me`), with
  case-insensitive username uniqueness validation, email format validation, preserved admin sign-in usernames, and automatic student
  JWT re-issuance on self-username change.
- 2026-12-20 — Added course ID and lab ID filters, best-first ranking (score percentage, then completion time), and
  response-chained 30-second auto-refresh to **Quiz results** via `/api/quiz/attempts` (`courseId`, `labId`, `sort=best`).
