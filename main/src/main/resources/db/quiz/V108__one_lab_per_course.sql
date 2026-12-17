-- V108: Regrouper chaque cours sous un seul laboratoire et uniformiser la difficulté.
-- SQLite / Flyway
--
-- Chaque ligne de quiz_courses représente désormais un laboratoire unique.
-- Les questions existantes et leurs réponses sont conservées.
-- Les titres des cinq cours sont renommés en titres de laboratoires.

-- Sauvegarde des difficultés avant leur uniformisation.
CREATE TABLE quiz_questions_difficulty_bkp AS
SELECT id, difficulty
FROM quiz_questions;

-- Sauvegarde des anciens intitulés pour faciliter une éventuelle vérification.
CREATE TABLE quiz_courses_title_bkp AS
SELECT id, title, description, category
FROM quiz_courses;

-- Renommer chaque cours en un laboratoire unique.
UPDATE quiz_courses
SET title = CASE title
    WHEN 'Day 1: Linux Fundamentals & CLI'
        THEN 'Lab 1: Linux Fundamentals & Command Line'
    WHEN 'Day 2: Users, Groups, Permissions & Services'
        THEN 'Lab 2: Users, Groups & Permissions'
    WHEN 'Day 3: Networking, SSH & Troubleshooting'
        THEN 'Lab 3: Networking, SSH & Troubleshooting'
    WHEN 'Day 4: Apache, PHP & MariaDB'
        THEN 'Lab 4: Apache, PHP & MariaDB'
    WHEN 'Day 5: WordPress, Moodle & Recovery'
        THEN 'Lab 5: WordPress, Moodle & Backup/Recovery'
    ELSE title
END
WHERE title IN (
    'Day 1: Linux Fundamentals & CLI',
    'Day 2: Users, Groups, Permissions & Services',
    'Day 3: Networking, SSH & Troubleshooting',
    'Day 4: Apache, PHP & MariaDB',
    'Day 5: WordPress, Moodle & Recovery'
);

-- Mettre à jour les descriptions pour présenter chaque cours comme un laboratoire unique.
UPDATE quiz_courses
SET description = CASE title
    WHEN 'Lab 1: Linux Fundamentals & Command Line'
        THEN 'Laboratoire 1 · Ubuntu/Linux, inspection système, arborescence, commandes de base, recherche avec grep, manipulation des fichiers et éditeurs Nano/Vim.'
    WHEN 'Lab 2: Users, Groups & Permissions'
        THEN 'Laboratoire 2 · Création et gestion des utilisateurs et groupes, sudo, permissions Linux, répertoires partagés, APT et gestion des services.'
    WHEN 'Lab 3: Networking, SSH & Troubleshooting'
        THEN 'Laboratoire 3 · Configuration et diagnostic réseau, OpenSSH et authentification par clés, UFW, processus, journaux système et tâches planifiées.'
    WHEN 'Lab 4: Apache, PHP & MariaDB'
        THEN 'Laboratoire 4 · Installation et configuration de la pile LAMP, VirtualHosts Apache, PHP, MariaDB, contrôle des ports et dépannage HTTP.'
    WHEN 'Lab 5: WordPress, Moodle & Backup/Recovery'
        THEN 'Laboratoire 5 · Déploiement de WordPress et Moodle dans une VM isolée, configuration des bases de données, permissions, sauvegarde et restauration.'
    ELSE description
END
WHERE title IN (
    'Lab 1: Linux Fundamentals & Command Line',
    'Lab 2: Users, Groups & Permissions',
    'Lab 3: Networking, SSH & Troubleshooting',
    'Lab 4: Apache, PHP & MariaDB',
    'Lab 5: WordPress, Moodle & Backup/Recovery'
);
