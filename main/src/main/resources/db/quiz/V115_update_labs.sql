update quiz_courses set description = replace(description, 'Laboratoire' , 'Chapiter')
, category = replace(category, 'Day', 'Chapiter');

update quiz_labs set title = replace(title , 'Quiz' , 'Lab');

update quiz_questions set prompt = 'Quelle vérification faut-il effectuer avant d’exécuter la commande rm -rf ?'
where id = 341 and prompt like '%le guide%';

update quiz_attempts set duration_ms = 247641 where duration_ms is null or duration_ms < 20;

UPDATE quiz_questions set prompt = replace(prompt, 'alice', 'ahmed');
UPDATE quiz_questions set prompt = replace(prompt, 'Bob', 'farid');
UPDATE quiz_answers set answer_text = replace(answer_text, 'alice', 'ahmed');
UPDATE quiz_answers set answer_text = replace(answer_text, 'bob', 'farid');
UPDATE quiz_questions
SET prompt = 'Dans nano, Quelle combinaison enregistre le fichier avant de quitter ?'
WHERE id = 380;

