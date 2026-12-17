
-- Uniformiser toutes les questions au niveau INTERMEDIATE.
UPDATE quiz_questions
SET difficulty = 'INTERMEDIATE'
WHERE difficulty <> 'INTERMEDIATE';


update quiz_labs set title = replace(title , 'Lab', 'Quiz de jour');
update quiz_labs set title = replace(title , 'Quiz de jour', 'Module');

select l.id,c.title, l.title from quiz_labs l join quiz_courses c on l.course_id = c.id
         where l.title like 'Module%';


select * from quiz_labs;
delete from quiz_labs where id not in (select lab_id from quiz_question_labs);
select * from quiz_question_labs;

update quiz_courses set title = replace(title, 'Lab' , 'Chapiter');

select * from quiz_questions_difficulty_bkp;

select * from quiz_questions where course_id = 1;

UPDATE quiz_questions AS q
SET difficulty = k.difficulty
FROM quiz_questions_difficulty_bkp AS k
WHERE q.id = k.id
  AND q.course_id = 1;--333
-- =====================================================
-- Day 1: Linux Fundamentals & Command Line (course_id = 2)
-- =====================================================

UPDATE quiz_labs SET title = 'Module 1: Linux Environment and Basic Commands'
WHERE id = 5 AND course_id = 2;

UPDATE quiz_labs SET title = 'Module 2: Filesystem Navigation and Directory Management'
WHERE id = 6 AND course_id = 2;

UPDATE quiz_labs SET title = 'Module 3: File Management, Search and Text Processing'
WHERE id = 7 AND course_id = 2;

UPDATE quiz_labs SET title = 'Module 4: Shell Usage and Text Editors'
WHERE id = 8 AND course_id = 2;


-- =====================================================
-- Day 2: Users, Groups, Permissions & Services (course_id = 3)
-- =====================================================

UPDATE quiz_labs SET title = 'Module 1: User and Group Administration'
WHERE id = 9 AND course_id = 3;

UPDATE quiz_labs SET title = 'Module 2: File Permissions and Ownership'
WHERE id = 10 AND course_id = 3;

UPDATE quiz_labs SET title = 'Module 3: Process Management and System Services'
WHERE id = 11 AND course_id = 3;

UPDATE quiz_labs SET title = 'Module 4: Sudo, Access Control and Service Administration'
WHERE id = 12 AND course_id = 3;


-- =====================================================
-- Day 3: Networking, SSH & Troubleshooting (course_id = 4)
-- =====================================================

UPDATE quiz_labs SET title = 'Module 1: Network Fundamentals and IP Configuration'
WHERE id = 13 AND course_id = 4;

UPDATE quiz_labs SET title = 'Module 2: Network Connectivity and Diagnostic Tools'
WHERE id = 14 AND course_id = 4;

UPDATE quiz_labs SET title = 'Module 3: SSH Configuration and Remote Access'
WHERE id = 15 AND course_id = 4;

UPDATE quiz_labs SET title = 'Module 4: Network Troubleshooting and Security'
WHERE id = 16 AND course_id = 4;


-- =====================================================
-- Day 4: Apache, PHP & MariaDB (course_id = 5)
-- =====================================================

UPDATE quiz_labs SET title = 'Module 1: Apache Web Server Installation and Configuration'
WHERE id = 17 AND course_id = 5;

UPDATE quiz_labs SET title = 'Module 2: Virtual Hosts and Web Server Administration'
WHERE id = 18 AND course_id = 5;

UPDATE quiz_labs SET title = 'Module 3: PHP Installation and Configuration'
WHERE id = 19 AND course_id = 5;

UPDATE quiz_labs SET title = 'Module 4: MariaDB Database Administration'
WHERE id = 20 AND course_id = 5;


-- =====================================================
-- Day 5: WordPress, Moodle & Backup/Recovery (course_id = 6)
-- =====================================================

UPDATE quiz_labs SET title = 'Module 1: WordPress Installation and Configuration'
WHERE id = 21 AND course_id = 6;

UPDATE quiz_labs SET title = 'Module 2: WordPress Administration and Management'
WHERE id = 22 AND course_id = 6;

UPDATE quiz_labs SET title = 'Module 3: Moodle Installation and Administration'
WHERE id = 23 AND course_id = 6;

UPDATE quiz_labs SET title = 'Module 4: Backup, Recovery and System Maintenance'
WHERE id = 24 AND course_id = 6;

SELECT
    l.id,
    l.course_id,
    c.title AS course_title,
    l.title AS module_title
FROM quiz_labs l
         JOIN quiz_courses c ON c.id = l.course_id
ORDER BY l.course_id, l.id;