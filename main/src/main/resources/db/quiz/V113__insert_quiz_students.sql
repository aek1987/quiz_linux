select * from quiz_students where login='youcef';--ubuntu26
select * from quiz_account_credentials where student_id=121;--ubuntu26

insert into main.quiz_students (id, login, display_name, email, level, status, role, created_at)
values  (13, 'charik', 'charik', '', 'BEGINNER', 'ACTIVE', 'STUDENT', '2026-12-18 14:25:55');

/*
insert into main.quiz_students (id, login, display_name, email, level, status, role, created_at)
values
        (107, 'zaiter merzoug', 'zaiter merzoug', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:42:41'),
        (117, 'RAHALI NADJIA', 'RAHALI NADJIA', '', 'INTERMEDIATE', 'ACTIVE', 'STUDENT', '2026-12-20 12:44:04');


*/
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

update quiz_account_credentials set created_at ='2026-12-20 12:42:41' where student_id > 117 and student_id <131;
update quiz_account_credentials set password_hash ='$2a$10$v1H7qou4gJnTc9upy0dLf.9rfxF7ttXQXzPO5ervR2IqVUiN8bTWO'
                                where student_id > 117 and student_id <131;

/*select * from quiz_courses where id=2;
select * from quiz_labs where course_id=2 and lab_no=1;
select * from quiz_results where id=1;
select * from quiz_attempts where id=1;*/

