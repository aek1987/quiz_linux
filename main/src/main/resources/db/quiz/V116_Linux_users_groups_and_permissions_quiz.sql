
-- V116: Linux users, groups and permissions quiz.
-- Course: 3
-- Lab: 17
-- Additive and idempotent: preserves existing questions and answers.

DROP TABLE IF EXISTS temp._v116_questions;
DROP TABLE IF EXISTS temp._v116_answers;

CREATE TEMP TABLE _v116_questions
(
    prompt      TEXT NOT NULL PRIMARY KEY,
    explanation TEXT NOT NULL
);

CREATE TEMP TABLE _v116_answers
(
    prompt      TEXT NOT NULL,
    answer_text TEXT NOT NULL,
    is_correct  INTEGER NOT NULL,
    position    INTEGER NOT NULL,
    PRIMARY KEY (prompt, position)
);

-- ============================================================
-- QUESTIONS
-- ============================================================

INSERT INTO _v116_questions (prompt, explanation)
VALUES

    (
        'Quelle commande crée un utilisateur amine avec son répertoire personnel /home/amine ?',
        'useradd -m crée le compte utilisateur ainsi que son répertoire personnel.'
    ),

    (
        'Quelle commande ajoute amine au groupe sudo sans supprimer ses autres groupes secondaires ?',
        'usermod -aG ajoute le groupe secondaire sans remplacer les groupes existants. L''option -a signifie append.'
    ),

    (
        'Comment renommer le groupe developpeurs en devops sans modifier ses membres ?',
        'groupmod -n nouveau ancien permet de renommer un groupe existant.'
    ),

    (
        'Quelle commande supprime le compte utilisateur amine ainsi que son répertoire personnel ?',
        'userdel -r supprime le compte utilisateur et son répertoire personnel.'
    ),

    (
        'Quelle commande permet de créer un groupe nommé devteam ?',
        'groupadd devteam crée un nouveau groupe sur le système.'
    ),

    (
        'Quelle commande affiche les groupes auxquels appartient l''utilisateur amine ?',
        'groups amine affiche les groupes primaire et secondaires de cet utilisateur.'
    ),

    (
        'Quelle commande attribue le propriétaire ahmed et le groupe devteam au fichier projet.txt ?',
        'chown ahmed:devteam projet.txt modifie simultanément le propriétaire et le groupe du fichier.'
    ),

    (
        'Quelle commande modifie uniquement le groupe associé au fichier projet.txt vers devteam ?',
        'chgrp devteam projet.txt change le groupe propriétaire sans modifier le propriétaire utilisateur.'
    ),

    (
        'Quelle commande attribue les permissions rwxr-x--- au fichier script.sh ?',
        'chmod 750 script.sh applique rwx au propriétaire, r-x au groupe et aucun droit aux autres.'
    ),

    (
        'Quelle commande modifie récursivement le propriétaire de /var/www/html vers www-data ?',
        'chown -R www-data /var/www/html applique le changement de propriétaire à tous les fichiers et sous-répertoires.'
    );



-- ============================================================
-- ANSWERS
-- ============================================================

INSERT INTO _v116_answers
(prompt, answer_text, is_correct, position)
VALUES

-- Q1: useradd -m
(
    'Quelle commande crée un utilisateur amine avec son répertoire personnel /home/amine ?',
    'sudo useradd -m amine', 1, 0
),
(
    'Quelle commande crée un utilisateur amine sans répertoire personnel ?',
    'sudo useradd -M amine', 0, 1
),
(
    'sudo groupadd -m amine', 0, 2 , 2
),
(
    'sudo usermod -m amine', 0, 3 , 3
),

-- Q2: usermod -aG
(
    'Quelle commande ajoute amine au groupe sudo sans supprimer ses autres groupes secondaires ?',
    'sudo usermod -aG sudo amine', 1, 0
),
(
    'sudo usermod -G sudo amine', 0, 1 , 1
),
(
    'sudo groupadd sudo amine', 0, 2 , 2
),
(
    'sudo userdel amine sudo', 0, 3 , 3
),

-- Q3: groupmod -n
(
    'Comment renommer le groupe developpeurs en devops sans modifier ses membres ?',
    'sudo groupmod -n devops developpeurs', 1, 0
),
(
    'sudo groupadd devops', 0, 1 , 2
),
(
    'sudo groupdel developpeurs', 0, 2 ,1
),
(
    'sudo usermod -l devops developpeurs', 0, 3 , 3
),

-- Q4: userdel -r
(
    'Quelle commande supprime le compte utilisateur amine ainsi que son répertoire personnel ?',
    'sudo userdel -r amine', 1, 0
),
(
    'sudo userdel amine', 0, 1 , 1
),
(
    'sudo groupdel amine', 0, 2 , 3
),
(
    'sudo usermod -r amine', 0, 3 , 2
),


-- Q5: groupadd
(
    'Quelle commande permet de créer un groupe nommé devteam ?',
    'sudo groupadd devteam', 1, 0
),
(
    'Quelle commande permet de créer un groupe nommé devteam ?',
    'sudo useradd devteam', 0, 1
),
(
    'Quelle commande permet de créer un groupe nommé devteam ?',
    'sudo groupmod devteam', 0, 2
),
(
    'Quelle commande permet de créer un groupe nommé devteam ?',
    'sudo groupdel devteam', 0, 3
),

-- Q6: groups
(
    'Quelle commande affiche les groupes auxquels appartient l''utilisateur amine ?',
    'groups amine', 1, 0
),
(
    'Quelle commande affiche les groupes auxquels appartient l''utilisateur amine ?',
    'whoami amine', 0, 1
),
(
    'Quelle commande affiche les groupes auxquels appartient l''utilisateur amine ?',
    'groupadd amine', 0, 2
),
(
    'Quelle commande affiche les groupes auxquels appartient l''utilisateur amine ?',
    'id -g amine', 0, 3
),

-- Q7: chown owner:group
(
    'Quelle commande attribue le propriétaire ahmed et le groupe devteam au fichier projet.txt ?',
    'sudo chown ahmed:devteam projet.txt', 1, 0
),
(
    'Quelle commande attribue le propriétaire ahmed et le groupe devteam au fichier projet.txt ?',
    'sudo chmod ahmed:devteam projet.txt', 0, 1
),
(
    'Quelle commande attribue le propriétaire ahmed et le groupe devteam au fichier projet.txt ?',
    'sudo chgrp ahmed:devteam projet.txt', 0, 2
),
(
    'Quelle commande attribue le propriétaire ahmed et le groupe devteam au fichier projet.txt ?',
    'sudo usermod ahmed:devteam projet.txt', 0, 3
),

-- Q8: chgrp
(
    'Quelle commande modifie uniquement le groupe associé au fichier projet.txt vers devteam ?',
    'sudo chgrp devteam projet.txt', 1, 0
),
(
    'Quelle commande modifie uniquement le groupe associé au fichier projet.txt vers devteam ?',
    'sudo chown devteam projet.txt', 0, 1
),
(
    'Quelle commande modifie uniquement le groupe associé au fichier projet.txt vers devteam ?',
    'sudo chmod devteam projet.txt', 0, 2
),
(
    'Quelle commande modifie uniquement le groupe associé au fichier projet.txt vers devteam ?',
    'sudo groupmod devteam projet.txt', 0, 3
),

-- Q9: chmod 750
(
    'Quelle commande attribue les permissions rwxr-x--- au fichier script.sh ?',
    'chmod 750 script.sh', 1, 0
),
(
    'Quelle commande attribue les permissions rwxr-x--- au fichier script.sh ?',
    'chmod 755 script.sh', 0, 1
),
(
    'Quelle commande attribue les permissions rwxr-x--- au fichier script.sh ?',
    'chmod 644 script.sh', 0, 2
),
(
    'Quelle commande attribue les permissions rwxr-x--- au fichier script.sh ?',
    'chmod 700 script.sh', 0, 3
),

-- Q10: chown -R
(
    'Quelle commande modifie récursivement le propriétaire de /var/www/html vers www-data ?',
    'sudo chown -R www-data /var/www/html', 1, 0
),
(
    'Quelle commande modifie récursivement le propriétaire de /var/www/html vers www-data ?',
    'sudo chown www-data /var/www/html', 0, 1
),
(
    'Quelle commande modifie récursivement le propriétaire de /var/www/html vers www-data ?',
    'sudo chmod -R www-data /var/www/html', 0, 2
),
(
    'Quelle commande modifie récursivement le propriétaire de /var/www/html vers www-data ?',
    'sudo chgrp -R www-data /var/www/html', 0, 3
);
-- ============================================================
-- INSERT QUESTIONS (skip existing questions)
-- ============================================================

INSERT INTO main.quiz_questions
(course_id, lab_id, prompt, explanation, difficulty)
SELECT
    3,
    17,
    q.prompt,
    q.explanation , 'INTERMEDIATE'
FROM _v116_questions q
WHERE NOT EXISTS (
    SELECT 1
    FROM main.quiz_questions existing
    WHERE existing.course_id = 3
      AND existing.lab_id = 17
      AND existing.prompt = q.prompt
);


-- ============================================================
-- INSERT ANSWERS (skip existing answers)
-- ============================================================

INSERT INTO main.quiz_answers
(question_id, answer_text, is_correct, position)
SELECT
    q.id,
    a.answer_text,
    a.is_correct,
    a.position
FROM _v116_answers a
         JOIN main.quiz_questions q
              ON q.course_id = 3
                  AND q.lab_id = 17
                  AND q.prompt = a.prompt
WHERE NOT EXISTS (
    SELECT 1
    FROM main.quiz_answers existing
    WHERE existing.question_id = q.id
      AND existing.answer_text = a.answer_text
);


-- ============================================================
-- CLEANUP
-- ============================================================

DROP TABLE IF EXISTS temp._v116_answers;
DROP TABLE IF EXISTS temp._v116_questions;
