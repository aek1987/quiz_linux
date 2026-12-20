
SELECT
    question_id,
    COUNT(*) AS total_answers,
    SUM(is_correct) AS correct_answers
FROM quiz_answers a join main.quiz_questions qq on a.question_id = qq.id
-- WHERE question_id BETWEEN 414 AND 417
GROUP BY question_id
ORDER BY question_id;

select quiz_questions.prompt from quiz_questions where id=1;