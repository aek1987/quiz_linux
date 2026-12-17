-- V107: Additional lab-oriented questions for the five Linux Bootcamp courses.
-- Source: Linux_Bootcamp_5_Days_Instructor.pdf and the course mapping in V106.
-- Additive and idempotent: existing courses/questions/answers are preserved.
-- part_no = 2 distinguishes these lab questions from the initial V106 question set.

DROP TABLE IF EXISTS temp._v107_lab_questions;
DROP TABLE IF EXISTS temp._v107_lab_missing_answers;

CREATE TEMP TABLE _v107_lab_questions
(
    day_no      INTEGER NOT NULL,
    difficulty  TEXT    NOT NULL,
    prompt      TEXT    NOT NULL,
    explanation TEXT    NOT NULL,
    correct     TEXT    NOT NULL,
    distractor1 TEXT    NOT NULL,
    distractor2 TEXT    NOT NULL,
    distractor3 TEXT    NOT NULL,
    PRIMARY KEY (day_no, difficulty, prompt)
);

INSERT INTO _v107_lab_questions
(day_no, difficulty, prompt, explanation, correct, distractor1, distractor2, distractor3)
VALUES
-- DAY 1 — Labos : navigation, arborescence, fichiers, recherche, chemins, éditeurs.
(1, 'BEGINNER',
 'Quelle commande affiche le nom de l’utilisateur connecté ?',
 'whoami affiche le compte utilisateur de la session courante.',
 'whoami', 'hostname', 'uname -r', 'pwd'),
(1, 'BEGINNER',
 'Quelle commande permet de lister les quinze premières entrées de /etc en format détaillé ?',
 'ls -la affiche les détails et head -n 15 limite la sortie aux quinze premières lignes.',
 'ls -la /etc | head -n 15', 'find /etc -delete', 'pwd /etc', 'cat /etc | tail -n 15'),
(1, 'BEGINNER',
 'Dans le labo de création de fichiers, quelle commande crée un fichier vide nommé temp.txt dans ~/company ?',
 'touch crée un fichier vide si celui-ci n’existe pas.',
 'touch ~/company/temp.txt', 'mkdir ~/company/temp.txt', 'cp ~/company temp.txt', 'rmdir ~/company/temp.txt'),
(1, 'INTERMEDIATE',
 'Dans le labo de manipulation des fichiers, quelle commande renomme deploy.sh en deploy_prod.sh dans le même dossier ?',
 'mv déplace ou renomme un fichier.',
 'mv deploy.sh deploy_prod.sh', 'cp deploy.sh deploy_prod.sh', 'rm deploy.sh deploy_prod.sh', 'touch deploy_prod.sh'),
(1, 'INTERMEDIATE',
 'Dans le labo find et grep, quelle commande compte les lignes contenant WARN dans sample_log.txt ?',
 'grep -c retourne le nombre de lignes correspondant au motif.',
 'grep -c WARN day1/sample_log.txt', 'grep -n WARN day1/sample_log.txt', 'find WARN day1/sample_log.txt', 'wc -w WARN day1/sample_log.txt'),
(1, 'ADVANCED',
 'Dans le labo sur les chemins, pourquoi cd etc/apache2 échoue-t-il depuis /home/participant si le dossier visé est /etc/apache2 ?',
 'Sans slash initial, le chemin est interprété relativement au répertoire courant.',
 'Le chemin est relatif ; il faut utiliser /etc/apache2', 'Le dossier /etc est réservé à root et ne peut jamais être parcouru', 'La commande cd ne fonctionne pas avec Apache', 'Le nom apache2 doit être écrit en majuscules'),
(1, 'INTERMEDIATE',
 'Dans le labo Nano, quelle combinaison enregistre le fichier avant de quitter ?',
 'Ctrl+O enregistre dans Nano, puis Ctrl+X quitte l’éditeur.',
 'Ctrl+O puis Ctrl+X', 'Ctrl+X puis Ctrl+W', 'Ctrl+K puis Ctrl+O', 'Ctrl+W puis Ctrl+C'),
(1, 'ADVANCED',
 'Dans le labo Vim, quelle commande remplace toutes les occurrences de development par production_lab dans le fichier ?',
 'La commande de substitution globale de Vim est :%s/ancien/nouveau/g.',
 ':%s/development/production_lab/g', ':s/development/production_lab', ':g/development/d', ':wq production_lab'),

-- DAY 2 — Labos : comptes, groupe partagé, setgid, fichier privé, APT.
(2, 'BEGINNER',
 'Dans le labo Alice et Bob, quelle commande crée le groupe de collaboration devteam ?',
 'groupadd crée un groupe local.',
 'sudo groupadd devteam', 'sudo useradd devteam', 'sudo usermod devteam', 'sudo passwd devteam'),
(2, 'BEGINNER',
 'Dans le labo des comptes, quelle option ajoute Alice au groupe devteam sans remplacer ses autres groupes secondaires ?',
 'usermod -aG ajoute le groupe secondaire tout en conservant les appartenances existantes.',
 'sudo usermod -aG devteam alice', 'sudo usermod -G devteam alice', 'sudo groupdel devteam', 'sudo deluser alice'),
(2, 'INTERMEDIATE',
 'Dans le labo du dossier partagé, quel propriétaire et groupe sont demandés pour /srv/project ?',
 'Le scénario prévoit root comme propriétaire et devteam comme groupe.',
 'root:devteam', 'alice:alice', 'bob:root', 'devteam:root'),
(2, 'INTERMEDIATE',
 'Dans le labo de collaboration, que permet le mode 2770 appliqué à /srv/project ?',
 'Le 2 active setgid ; les nouveaux fichiers héritent du groupe du répertoire. 770 réserve les accès au propriétaire et au groupe.',
 'L’héritage du groupe devteam et l’accès limité au propriétaire/groupe', 'L’accès en écriture à tous les utilisateurs', 'La lecture seule pour Alice et Bob', 'La suppression automatique des fichiers après fermeture de session'),
(2, 'INTERMEDIATE',
 'Dans le labo, quelle permission doit être appliquée à /home/alice/secret.txt ?',
 'Le mode 600 donne lecture et écriture au propriétaire et aucun droit au groupe ou aux autres.',
 '600', '644', '750', '777'),
(2, 'BEGINNER',
 'Dans le labo APT, quelle commande vérifie que le paquet tree est installé ?',
 'dpkg -l liste les paquets connus du gestionnaire Debian ; grep filtre la ligne tree.',
 'dpkg -l | grep tree', 'apt-get purge tree', 'tree --remove', 'sudo groupadd tree'),
(2, 'INTERMEDIATE',
 'Après le test du paquet tree, quelle commande le labo utilise-t-il pour le désinstaller complètement avec sa configuration ?',
 'apt-get purge supprime le paquet ainsi que ses fichiers de configuration gérés par le paquet.',
 'sudo apt-get purge -y tree', 'sudo apt-get update tree', 'sudo apt-get install tree', 'dpkg -l tree'),

-- DAY 3 — Labos : processus, signaux, systemd, cron, journaux.
(3, 'BEGINNER',
 'Dans le labo des processus, que signifie le symbole & dans la commande sleep 300 & ?',
 'Le symbole & lance la commande en arrière-plan et rend la main au shell.',
 'Lancer le processus en arrière-plan', 'Arrêter immédiatement le processus', 'Exécuter la commande avec root', 'Répéter la commande 300 fois'),
(3, 'INTERMEDIATE',
 'Dans le labo des processus, quelle commande permet de retrouver le PID du processus sleep ?',
 'pgrep -a recherche les processus par nom et affiche leurs PID ainsi que leur ligne de commande.',
 'pgrep -a sleep', 'chmod sleep', 'systemctl sleep', 'df -h sleep'),
(3, 'INTERMEDIATE',
 'Dans le labo des signaux, quel signal met temporairement un processus en pause ?',
 'SIGSTOP suspend le processus ; SIGCONT permet ensuite de le reprendre.',
 'SIGSTOP', 'SIGTERM', 'SIGHUP', 'SIGINT'),
(3, 'INTERMEDIATE',
 'Après avoir suspendu un processus avec SIGSTOP, quel signal le reprend ?',
 'SIGCONT fait reprendre l’exécution d’un processus suspendu.',
 'SIGCONT', 'SIGKILL', 'SIGSTOP', 'SIGTERM'),
(3, 'BEGINNER',
 'Dans le labo systemd consacré à SSH, quelle commande active le démarrage automatique du service ?',
 'systemctl enable configure le lancement du service au démarrage du système.',
 'sudo systemctl enable ssh', 'sudo systemctl status ssh', 'sudo systemctl disable ssh', 'sudo journalctl -u ssh'),
(3, 'INTERMEDIATE',
 'Dans le labo Cron, quelle commande ouvre le crontab de root pour planifier la sauvegarde ?',
 'sudo crontab -e édite la table cron de root.',
 'sudo crontab -e', 'crontab -l', 'systemctl edit ssh', 'journalctl -u cron'),
(3, 'ADVANCED',
 'Dans le labo de sauvegarde planifiée, où le script doit-il déposer les archives générées ?',
 'Le script du labo utilise /var/backups/home_backups comme répertoire de destination.',
 '/var/backups/home_backups', '/etc/cron.daily', '/var/www/html', '/home/participant/.ssh'),
(3, 'INTERMEDIATE',
 'Pour consulter les erreurs système depuis le dernier démarrage dans le labo de journaux, quelle commande est utilisée ?',
 'journalctl -p err -b filtre les messages de niveau erreur depuis le démarrage courant.',
 'journalctl -p err -b', 'journalctl --disk-usage', 'journalctl -u ssh -f', 'tail -f /etc/passwd'),

-- DAY 4 — Labos : réseau, SSH, clés, UFW, ports et contrôles de services web.
(4, 'BEGINNER',
 'Dans le labo réseau, quelle commande affiche les adresses IP des interfaces ?',
 'ip addr affiche les adresses configurées sur les interfaces réseau.',
 'ip addr', 'ip route', 'dig ubuntu.com', 'ss -tulpn'),
(4, 'INTERMEDIATE',
 'Dans le labo réseau, quelle commande affiche la passerelle et les routes connues du système ?',
 'ip route affiche la table de routage.',
 'ip route', 'ip addr', 'ping -c 3 8.8.8.8', 'hostname'),
(4, 'BEGINNER',
 'Dans le labo OpenSSH, quel paquet fournit le serveur SSH à installer sur la VM ?',
 'openssh-server installe le démon SSH qui accepte les connexions entrantes.',
 'openssh-server', 'openssh-client-only', 'ufw', 'apache2'),
(4, 'INTERMEDIATE',
 'Dans le labo d’authentification par clé, quel outil installe la clé publique sur le compte distant ?',
 'ssh-copy-id ajoute la clé publique au fichier authorized_keys du compte distant.',
 'ssh-copy-id', 'ssh-keygen', 'sshd -t', 'scp -r /etc/ssh'),
(4, 'INTERMEDIATE',
 'Dans le labo UFW, quelle règle doit être ajoutée avant l’activation du pare-feu pour préserver l’administration SSH ?',
 'Le labo autorise OpenSSH avant ufw enable afin de ne pas bloquer l’accès distant.',
 'sudo ufw allow OpenSSH', 'sudo ufw deny OpenSSH', 'sudo ufw delete allow OpenSSH', 'sudo ufw reset'),
(4, 'INTERMEDIATE',
 'Dans le labo UFW, quels ports web sont autorisés pour HTTP et HTTPS ?',
 'Le labo ajoute des règles entrantes pour TCP 80 et TCP 443.',
 '80/tcp et 443/tcp', '22/tcp et 3306/tcp', '53/udp et 25/tcp', '21/tcp et 23/tcp'),
(4, 'ADVANCED',
 'Dans le labo d’inspection des ports, quel résultat est attendu pour le port 3306 ?',
 'Le labo demande de vérifier que le port MariaDB/MySQL 3306 n’est pas exposé en écoute sur toutes les interfaces.',
 'Le port 3306 ne doit pas être exposé', 'Le port 3306 doit être ouvert à Internet', 'Le port 3306 doit remplacer SSH', 'Le port 3306 doit être redirigé vers le port 80'),
(4, 'INTERMEDIATE',
 'Dans le labo de diagnostic réseau, quelle commande teste la résolution DNS de ubuntu.com et affiche uniquement l’adresse retournée ?',
 'dig avec +short limite la sortie aux réponses DNS.',
 'dig ubuntu.com +short', 'ip route ubuntu.com', 'ss -tulpn ubuntu.com', 'ping -DNS ubuntu.com'),

-- DAY 5 — Labos : Moodle, WordPress, base de données, PHP, permissions et restauration.
(5, 'BEGINNER',
 'Dans le labo Moodle, quel nom de base de données est créé pour l’application ?',
 'Le guide demande de créer une base nommée moodle.',
 'moodle', 'wordpress', 'training_app', 'moodledata'),
(5, 'INTERMEDIATE',
 'Dans le labo Moodle, quel encodage/collation est demandé pour la base ?',
 'La base Moodle est créée en utf8mb4 avec la collation utf8mb4_unicode_ci.',
 'utf8mb4 / utf8mb4_unicode_ci', 'latin1 / latin1_swedish_ci', 'ascii / ascii_bin', 'utf16 / utf16_general_ci'),
(5, 'INTERMEDIATE',
 'Dans le labo Moodle, où le répertoire de données moodledata doit-il être placé ?',
 'Le répertoire de données doit rester en dehors du DocumentRoot pour ne pas être publié directement par Apache.',
 'Hors du DocumentRoot, par exemple /var/moodledata', 'Dans /var/www/html/moodle', 'Dans /etc/apache2/sites-enabled', 'Dans /var/log/apache2'),
(5, 'INTERMEDIATE',
 'Dans le labo Moodle, quelle valeur doit être configurée pour memory_limit dans php.ini ?',
 'Le guide fixe memory_limit à 256M pour l’environnement de formation Moodle.',
 '256M', '64M', '50M', '1024K'),
(5, 'BEGINNER',
 'Dans le labo WordPress, quel module Apache doit être activé pour prendre en charge les règles de réécriture ?',
 'mod_rewrite est activé avec a2enmod rewrite.',
 'rewrite', 'ssl', 'cgi', 'userdir'),
(5, 'INTERMEDIATE',
 'Dans le labo WordPress, quel compte de base de données dédié est prévu dans le scénario ?',
 'Le guide crée le compte wpuser@localhost pour la base WordPress.',
 'wpuser@localhost', 'root@%', 'moodleuser@localhost', 'www-data@localhost'),
(5, 'INTERMEDIATE',
 'Dans le labo WordPress, quel propriétaire est attribué récursivement au répertoire de l’application ?',
 'Le guide attribue les fichiers WordPress à l’utilisateur et au groupe du serveur web.',
 'www-data:www-data', 'root:root', 'participant:participant', 'mysql:mysql'),
(5, 'ADVANCED',
 'Dans le labo de sauvegarde, pourquoi faut-il conserver une sauvegarde SQL et une archive des fichiers du site ?',
 'La sauvegarde SQL contient les données de la base ; l’archive conserve les fichiers de l’application. Les deux sont nécessaires à une restauration complète.',
 'Elles couvrent ensemble la base de données et les fichiers du site', 'L’archive remplace toujours la base SQL', 'Le dump SQL contient automatiquement les fichiers PHP et médias', 'Elles servent uniquement à accélérer Apache');

-- Insert questions into the existing five courses. The prompt check makes reruns safe.
INSERT INTO quiz_questions(course_id, difficulty, prompt, explanation, part_no)
SELECT c.id, q.difficulty, q.prompt, q.explanation, 2
FROM _v107_lab_questions q
JOIN quiz_courses c
  ON c.title = CASE q.day_no
      WHEN 1 THEN 'Day 1: Linux Fundamentals & CLI'
      WHEN 2 THEN 'Day 2: Users, Groups, Permissions & Services'
      WHEN 3 THEN 'Day 3: Networking, SSH & Troubleshooting'
      WHEN 4 THEN 'Day 4: Apache, PHP & MariaDB'
      WHEN 5 THEN 'Day 5: WordPress, Moodle & Recovery'
  END
WHERE NOT EXISTS (
    SELECT 1
    FROM quiz_questions existing
    WHERE existing.course_id = c.id
      AND existing.prompt = q.prompt
);

-- Add four answer choices only when the question has no answers yet.
CREATE TEMP TABLE _v107_lab_missing_answers AS
SELECT question.id AS question_id,
       q.correct, q.distractor1, q.distractor2, q.distractor3
FROM quiz_questions question
JOIN quiz_courses c ON c.id = question.course_id
JOIN _v107_lab_questions q
  ON question.prompt = q.prompt
 AND question.difficulty = q.difficulty
JOIN (
    SELECT 1 AS day_no, 'Day 1: Linux Fundamentals & CLI' AS title
    UNION ALL SELECT 2, 'Day 2: Users, Groups, Permissions & Services'
    UNION ALL SELECT 3, 'Day 3: Networking, SSH & Troubleshooting'
    UNION ALL SELECT 4, 'Day 4: Apache, PHP & MariaDB'
    UNION ALL SELECT 5, 'Day 5: WordPress, Moodle & Recovery'
) d ON d.day_no = q.day_no AND d.title = c.title
WHERE NOT EXISTS (
    SELECT 1 FROM quiz_answers a WHERE a.question_id = question.id
);

INSERT INTO quiz_answers(question_id, answer_text, is_correct, position)
SELECT question_id, correct, 1, 0 FROM _v107_lab_missing_answers;

INSERT INTO quiz_answers(question_id, answer_text, is_correct, position)
SELECT question_id, distractor1, 0, 1 FROM _v107_lab_missing_answers;

INSERT INTO quiz_answers(question_id, answer_text, is_correct, position)
SELECT question_id, distractor2, 0, 2 FROM _v107_lab_missing_answers;

INSERT INTO quiz_answers(question_id, answer_text, is_correct, position)
SELECT question_id, distractor3, 0, 3 FROM _v107_lab_missing_answers;

DROP TABLE temp._v107_lab_missing_answers;
DROP TABLE temp._v107_lab_questions;
