--V105
select *
from flyway_schema_history
order by version desc;

delete
from flyway_schema_history
where version = 106;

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

select *
from quiz_labs

