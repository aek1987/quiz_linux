
DELETE FROM quiz_questions WHERE id in(105 , 201,202);--3
DELETE FROM quiz_answers WHERE question_id in(105 , 201,202); --3*4 =12

delete from quiz_courses where id=1;
delete from quiz_answers where id in (select id from quiz_questions where course_id=1 );

delete from quiz_questions where course_id=1;
