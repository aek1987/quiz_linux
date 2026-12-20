--V105
select *
from flyway_schema_history
order by version desc;

delete
from main.flyway_schema_history
where version = 115;

select lab_id
from quiz_questions;
select lab_id
from quiz_attempts;

ALTER TABLE quiz_questions
    drop COLUMN lab_id;
ALTER TABLE quiz_attempts
    drop COLUMN lab_id;

ALTER TABLE quiz_attempts
    DROP COLUMN duration_ms;

select *
from quiz_students;
select login, password_hash
from quiz_students
         join main.quiz_account_credentials qac on quiz_students.id = qac.student_id;
select *
from quiz_account_credentials;

SELECT s.*,
       (SELECT COUNT(*) FROM quiz_attempts a WHERE s.id = a.student_id AND a.completed_at IS NOT NULL) attempt_count,
       COALESCE((SELECT ROUND(AVG(100.0 * a.score / NULLIF(a.total, 0)))
                 FROM quiz_attempts a
                 WHERE s.id = a.student_id
                   AND a.completed_at IS NOT NULL), 0)                                                 average_score
FROM quiz_students s
WHERE s.login = 'charik2';

select *
from quiz_answers
where length(answer_text) > 20;
select distinct prompt, explanation
from quiz_questions; --333
select distinct prompt, explanation
from quiz_questions
where prompt not like 'Which Linux command would you use to%';


select distinct course_id, difficulty
from quiz_questions;


select *
from quiz_courses;

select *
from quiz_students
where id between 111 and 120;



SELECT
    l.id,
    l.course_id,
    c.title AS course_title,
    l.title AS module_title
FROM quiz_labs l
         JOIN quiz_courses c ON c.id = l.course_id
ORDER BY l.course_id, l.id;


select l.id,c.title, l.title from quiz_labs l join quiz_courses c on l.course_id = c.id
where l.title like 'Module%';


select * from quiz_labs;
delete from quiz_labs where id not in (select lab_id from quiz_question_labs);
select * from quiz_question_labs;


SELECT *,0 question_count,0 attempt_count FROM quiz_courses;

select id, quiz_questions.prompt , quiz_questions.explanation from quiz_questions where id in(
select question_id from quiz_answers group by question_id
having count(question_id)<2);

select * from quiz_answers where question_id >=414 and question_id <418;