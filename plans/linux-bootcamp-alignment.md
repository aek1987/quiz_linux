# Plan: Align LearnSpace Linux Bootcamp to Instructor Deck

## Objective
Align the Linux learning experience with `../Linux_Bootcamp_5_Days_Instructor.md` while preserving existing authentication, course/question APIs, and Flyway history.

## Steps
1. Update `main/src/main/resources/static/app/login/login.html` branding and French copy to identify the 5-day Ubuntu Linux bootcamp; preserve the form fields and login script contract.
2. Update the existing Linux course description and add a new Flyway quiz migration with practical, French questions derived from the five-day agenda, labs, safety guidance, and final project. Make SQL idempotent and SQLite-compatible, and add exactly four options per seeded question.
3. Review the diff and migration SQL for consistency with schema and existing conventions. Do not run builds or tests per the repository skill’s IDE workflow.

## Source outline
- Day 1: Ubuntu/Linux foundations, filesystem, CLI, Nano/Vim; labs for navigation, files, search, editing, and paths.
- Day 2: users/groups, permissions, APT, processes, systemd, cron.
- Day 3: networking, SSH/keys, UFW, logs, troubleshooting.
- Day 4: Apache, PHP 7.0, MariaDB, VirtualHosts, web troubleshooting.
- Day 5: legacy WordPress/Moodle, backups/restoration, final project.
- Training environment: Ubuntu 16.04 in isolated VirtualBox lab only; never public production.

