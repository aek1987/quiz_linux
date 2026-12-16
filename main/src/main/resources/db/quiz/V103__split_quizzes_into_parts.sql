-- Divide every course and difficulty level into four balanced parts.
ALTER TABLE quiz_questions ADD COLUMN part_no INTEGER NOT NULL DEFAULT 1 CHECK (part_no BETWEEN 1 AND 4);

UPDATE quiz_questions
SET part_no = (
    SELECT MIN(4, CAST((
        (SELECT COUNT(*)
         FROM quiz_questions earlier
         WHERE earlier.course_id = quiz_questions.course_id
           AND earlier.difficulty = quiz_questions.difficulty
           AND earlier.id <= quiz_questions.id) - 1
    ) * 4 / (
        SELECT COUNT(*)
        FROM quiz_questions same_level
        WHERE same_level.course_id = quiz_questions.course_id
          AND same_level.difficulty = quiz_questions.difficulty
    ) AS INTEGER) + 1)
);

CREATE INDEX IF NOT EXISTS idx_quiz_questions_part ON quiz_questions(course_id, difficulty, part_no);

ALTER TABLE quiz_attempts ADD COLUMN part_no INTEGER NOT NULL DEFAULT 1 CHECK (part_no BETWEEN 1 AND 4);
