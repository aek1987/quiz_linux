INSERT INTO quiz_answers
(question_id, answer_text, is_correct, position)
SELECT question_id, answer_text, 0, position
FROM (
         SELECT 414 AS question_id, 'sudo useradd -M amine' AS answer_text, 1 AS position
         UNION ALL SELECT 414, 'sudo groupadd -m amine', 2
         UNION ALL SELECT 414, 'sudo usermod -m amine', 3

         UNION ALL SELECT 415, 'sudo usermod -G sudo amine', 1
         UNION ALL SELECT 415, 'sudo groupadd sudo amine', 2
         UNION ALL SELECT 415, 'sudo userdel amine sudo', 3

         UNION ALL SELECT 416, 'sudo groupadd devops', 1
         UNION ALL SELECT 416, 'sudo groupdel developpeurs', 2
         UNION ALL SELECT 416, 'sudo usermod -l devops developpeurs', 3

         UNION ALL SELECT 417, 'sudo userdel amine', 1
         UNION ALL SELECT 417, 'sudo groupdel amine', 2
         UNION ALL SELECT 417, 'sudo usermod -r amine', 3
     ) AS missing
WHERE NOT EXISTS (
    SELECT 1
    FROM quiz_answers a
    WHERE a.question_id = missing.question_id
      AND a.position = missing.position
);