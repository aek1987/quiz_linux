INSERT OR IGNORE INTO main.quiz_students
(id, login, display_name, email, level, status, role, created_at)
VALUES
    (118, 'hiba + mohamed', 'hiba + mohamed', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
    (119, 'Med Belkebir youcef + boualem halim', 'Med Belkebir youcef + boualem halim', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
    (120, 'kouadri', 'kouadri', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
    (121, 'youcef', 'youcef', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
    (122, 'toufik', 'toufik', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
    (123, 'bakiri.elmokedem', 'bakiri.elmokedem', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
    (124, 'khaled', 'khaled', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
    (125, 'sofiane', 'sofiane', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
    (126, 'c.web', 'c.web', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
    (127, 'zaiter merzoug', 'zaiter merzoug', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
    (128, 'farouk', 'farouk', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
    (129, 'rahim', 'rahim', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
    (130, 'ali', 'ali', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41');


insert OR IGNORE into quiz_account_credentials (student_id, password_hash)
SELECT id, '$2a$10$v1H7qou4gJnTc9upy0dLf.9rfxF7ttXQXzPO5ervR2IqVUiN8bTWO'
from quiz_students
where id > 117;

update quiz_account_credentials set password_hash ='$2a$10$v1H7qou4gJnTc9upy0dLf.9rfxF7ttXQXzPO5ervR2IqVUiN8bTWO'
                                ,created_at ='2026-12-20 12:42:41'
                                where student_id > 117 and student_id <131;


