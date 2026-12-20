
select * from quiz_questions where course_id = ;

select * from quiz_courses where title like 'Chapiter 2%'  ;--3
select * from quiz_labs where title = 'Lab 3' and course_id = 3;--17

select course_id,lab_id, prompt, explanation from quiz_questions
         --join main.quiz_answers qa on quiz_questions.id = qa.question_id
         where course_id=3 and lab_id=2 limit 1
;
select * from quiz_answers where question_id=342;