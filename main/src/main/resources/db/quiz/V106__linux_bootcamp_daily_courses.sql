-- Five ordered, data-only courses built from Linux_Bootcamp_5_Days_Instructor.md.
DROP TABLE IF EXISTS temp._bootcamp_day_missing_answers;
DROP TABLE IF EXISTS temp._bootcamp_day_questions;
DROP TABLE IF EXISTS temp._bootcamp_day_courses;

CREATE TEMP TABLE _bootcamp_day_courses
(
    day_no      INTEGER PRIMARY KEY,
    title       TEXT NOT NULL,
    description TEXT NOT NULL
);

INSERT INTO _bootcamp_day_courses
VALUES (1, 'Day 1: Linux Fundamentals & CLI',
        'Jour 1 · Ubuntu/Linux, inspection système, arborescence, commandes de base, recherche avec grep, Nano et Vim. Environnement Ubuntu 16.04 réservé à une VM isolée.'),
       (2, 'Day 2: Users, Groups, Permissions & Services',
        'Jour 2 · Utilisateurs, groupes, sudo, permissions sécurisées, APT, processus, systemd et tâches cron.'),
       (3, 'Day 3: Networking, SSH & Troubleshooting',
        'Jour 3 · Configuration réseau, OpenSSH et clés, UFW, ports, journaux systemd et dépannage.'),
       (4, 'Day 4: Apache, PHP & MariaDB',
        'Jour 4 · Pile LAMP sur l’environnement de formation, Apache VirtualHosts, PHP, MariaDB et dépannage HTTP.'),
       (5, 'Day 5: WordPress, Moodle & Recovery',
        'Jour 5 · Déploiement legacy en laboratoire isolé, sauvegarde, restauration et projet final évalué sur 100 points.');

INSERT INTO quiz_courses(title, description, category, published)
SELECT d.title, d.description, 'Linux Bootcamp · Day ' || d.day_no, 1
FROM _bootcamp_day_courses d
WHERE NOT EXISTS (SELECT 1 FROM quiz_courses c WHERE c.title = d.title);

CREATE TEMP TABLE _bootcamp_day_questions
(
    day_no      INTEGER NOT NULL,
    difficulty  TEXT    NOT NULL,
    seq         INTEGER NOT NULL,
    prompt      TEXT    NOT NULL,
    explanation TEXT    NOT NULL,
    correct     TEXT    NOT NULL,
    distractor1 TEXT    NOT NULL,
    distractor2 TEXT    NOT NULL,
    distractor3 TEXT    NOT NULL,
    PRIMARY KEY (day_no, difficulty, seq)
);

INSERT INTO _bootcamp_day_questions
VALUES
-- Day 1: paths, core commands, editors, and shell safety.
(1, 'BEGINNER', 1, 'Quelle commande affiche le répertoire de travail courant ?',
 'pwd affiche le chemin du répertoire courant.', 'pwd', 'ls', 'whoami', 'hostname'),
(1, 'BEGINNER', 2, 'Quel répertoire contient les fichiers de configuration système ?',
 'Les fichiers de configuration système se trouvent principalement dans /etc.', '/etc', '/var', '/bin', '/tmp'),
(1, 'BEGINNER', 3, 'Quelle commande crée aussi les répertoires parents manquants dans a/b/c ?',
 'mkdir -p crée toute l’arborescence si ses parents n’existent pas.', 'mkdir -p a/b/c', 'touch a/b/c', 'rmdir a/b/c',
 'cp a b c'),
(1, 'INTERMEDIATE', 4, 'Quelle option de grep trouve error même si le journal contient ERROR ?',
 'grep -i ignore la différence entre majuscules et minuscules.', 'grep -i error /var/log/syslog',
 'grep -v error /var/log/syslog', 'grep -n error /var/log/syslog', 'grep -c error /var/log/syslog'),
(1, 'INTERMEDIATE', 5, 'Dans Nano, quel raccourci enregistre le fichier ?',
 'Ctrl+O écrit le contenu du fichier dans Nano.', 'Ctrl+O', 'Ctrl+X', 'Ctrl+W', 'Ctrl+K'),
(1, 'INTERMEDIATE', 6, 'Dans Vim, quelle commande quitte sans enregistrer les modifications ?',
 ':q! quitte Vim en abandonnant les modifications non enregistrées.', ':q!', ':wq', ':w', ':x'),
(1, 'ADVANCED', 7, 'Quel symbole transmet la sortie d’une commande à l’entrée de la suivante ?',
 'Le pipe | relie la sortie standard d’une commande à l’entrée de la suivante.', '|', ';', '&&', '||'),
(1, 'ADVANCED', 8, 'Avant un rm -rf, quelle vérification le guide recommande-t-il ?',
 'Vérifier le chemin courant et les fichiers ciblés avec pwd et ls réduit le risque de supprimer le mauvais contenu.',
 'Vérifier le chemin avec pwd et ls', 'Exécuter rm avec sudo sans vérifier', 'Remplacer le chemin par /',
 'Désactiver les permissions Linux'),

-- Day 2: identity, permissions, packages, services, and cron.
(2, 'BEGINNER', 1, 'Quelle commande ajoute alice au groupe devteam tout en conservant ses autres groupes ?',
 'usermod -aG ajoute le groupe secondaire sans remplacer les groupes existants.', 'sudo usermod -aG devteam alice',
 'sudo usermod -G devteam alice', 'sudo groupdel devteam', 'sudo deluser alice devteam'),
(2, 'BEGINNER', 2, 'Quelle permission numérique correspond à rwxr-x--- ?',
 '7 donne rwx au propriétaire, 5 donne r-x au groupe et 0 donne aucun droit aux autres.', '750', '755', '640', '700'),
(2, 'BEGINNER', 3, 'Quelle commande actualise l’index local des paquets APT ?',
 'apt-get update récupère l’index des paquets; elle n’installe pas les mises à niveau.', 'sudo apt-get update',
 'sudo apt-get upgrade', 'sudo apt-get purge', 'dpkg -l'),
(2, 'INTERMEDIATE', 4, 'Pourquoi envoyer kill -15 avant kill -9 ?',
 'SIGTERM (-15) demande un arrêt propre avant le signal SIGKILL plus brutal.',
 'Pour demander un arrêt propre au processus', 'Pour redémarrer le noyau', 'Pour afficher les permissions du processus',
 'Pour ajouter un groupe au processus'),
(2, 'INTERMEDIATE', 5, 'Quelle commande démarre SSH immédiatement et l’active au démarrage ?',
 'enable --now configure le démarrage automatique et démarre le service tout de suite.',
 'sudo systemctl enable --now ssh', 'sudo systemctl enable ssh', 'sudo systemctl status ssh',
 'sudo systemctl reload ssh'),
(2, 'INTERMEDIATE', 6, 'Quelle commande ouvre le crontab de l’utilisateur pour planifier une tâche ?',
 'crontab -e ouvre la table cron de l’utilisateur pour édition.', 'crontab -e', 'crontab -l', 'systemctl edit cron',
 'journalctl -u cron'),
(2, 'ADVANCED', 7, 'Que signifie le 2 dans chmod 2770 /srv/project ?',
 'Le bit setgid fait hériter aux nouveaux fichiers le groupe du répertoire partagé.',
 'Activer setgid et l’héritage du groupe', 'Donner le droit d’écriture à tous', 'Retirer les droits du propriétaire',
 'Activer le bit sticky'),
(2, 'ADVANCED', 8, 'Quel outil faut-il utiliser pour modifier /etc/sudoers en validant sa syntaxe ?',
 'visudo vérifie la syntaxe sudoers avant d’enregistrer la configuration.', 'sudo visudo', 'sudo nano /etc/sudoers',
 'sudo chmod 777 /etc/sudoers', 'sudo usermod /etc/sudoers'),

-- Day 3: network inspection, SSH, UFW, logs, and diagnosis.
(3, 'BEGINNER', 1, 'Quelle commande du bootcamp liste les ports TCP et UDP en écoute ?',
 'ss -tulpn affiche les sockets TCP/UDP en écoute et les informations de processus.', 'ss -tulpn', 'ip addr', 'ping',
 'hostname -I'),
(3, 'BEGINNER', 2, 'Quel outil copie une clé publique SSH vers un serveur ?',
 'ssh-copy-id installe la clé publique sur le compte distant.', 'ssh-copy-id', 'ssh-keygen', 'scp', 'ss'),
(3, 'BEGINNER', 3, 'Quel est le port par défaut de MariaDB/MySQL ?',
 'Le port TCP par défaut de MariaDB/MySQL est 3306.', '3306', '22', '80', '5432'),
(3, 'INTERMEDIATE', 4, 'Quelle commande faut-il autoriser avant d’activer UFW sur un serveur administré par SSH ?',
 'Autoriser OpenSSH avant ufw enable évite de bloquer la session distante.', 'sudo ufw allow OpenSSH',
 'sudo ufw deny OpenSSH', 'sudo ufw reset', 'sudo ufw disable'),
(3, 'INTERMEDIATE', 5, 'Quelle commande valide la syntaxe de /etc/ssh/sshd_config ?',
 'sshd -t teste la configuration du démon SSH.', 'sudo sshd -t', 'sudo systemctl restart ssh', 'sudo ufw status',
 'sudo ssh-keygen -t rsa'),
(3, 'INTERMEDIATE', 6, 'Quelle commande suit en direct les journaux du service Apache ?',
 'journalctl -u apache2 -f suit les nouvelles lignes du journal Apache.', 'journalctl -u apache2 -f',
 'journalctl --failed', 'grep apache2 /etc/hosts', 'tail -f /etc/ssh/sshd_config'),
(3, 'ADVANCED', 7, 'df -h indique que / est plein à 100 %. Quelle conséquence est plausible ?',
 'Un disque système plein peut empêcher l’écriture des journaux et perturber la base ou les connexions.',
 'Les journaux ou la base peuvent échouer à écrire', 'Le port SSH change automatiquement', 'UFW ouvre tous les ports',
 'Les clés SSH sont copiées automatiquement'),
(3, 'ADVANCED', 8,
 'Un service est indisponible. Quelle première commande du guide aide à repérer les unités en échec ?',
 'systemctl --failed liste rapidement les services systemd en échec.', 'systemctl --failed', 'sudo apt-get upgrade',
 'chmod 755 /etc', 'crontab -e'),

-- Day 4: LAMP installation, VirtualHosts, least privilege, and HTTP errors.
(4, 'BEGINNER', 1, 'Quelle commande installe Apache2 avec APT sur le système du labo ?',
 'Le guide installe Apache avec apt-get install.', 'sudo apt-get install -y apache2', 'sudo apt-get update apache2',
 'sudo apache2ctl install', 'sudo a2ensite apache2'),
(4, 'BEGINNER', 2, 'Où place-t-on les fichiers de VirtualHost avant de les activer sur Ubuntu 16.04 ?',
 'Les fichiers de sites Apache disponibles se trouvent dans /etc/apache2/sites-available.',
 '/etc/apache2/sites-available', '/var/log/apache2', '/etc/ssh/sshd_config', '/var/moodledata'),
(4, 'BEGINNER', 3, 'Quelle commande affiche la version de PHP installée ?', 'php -v affiche la version de PHP CLI.',
 'php -v', 'php -l', 'apache2 -v', 'mysql --version'),
(4, 'INTERMEDIATE', 4, 'Quelle commande valide la configuration Apache avant un reload ?',
 'apache2ctl configtest détecte les erreurs de syntaxe avant de recharger Apache.', 'sudo apache2ctl configtest',
 'sudo systemctl reload apache2', 'sudo a2dissite 000-default.conf', 'sudo tail /etc/hosts'),
(4, 'INTERMEDIATE', 5, 'Quelle commande active le VirtualHost site1.conf ?',
 'a2ensite active le site Apache disponible.', 'sudo a2ensite site1.conf', 'sudo a2enmod site1.conf',
 'sudo systemctl enable site1.conf', 'sudo apache2ctl start site1.conf'),
(4, 'INTERMEDIATE', 6, 'Quel code HTTP correspond au refus d’accès par permissions ou Require all denied ?',
 '403 Forbidden signale que le serveur a compris la requête mais refuse l’accès.', '403 Forbidden', '200 OK',
 '301 Moved Permanently', '500 Internal Server Error'),
(4, 'ADVANCED', 7, 'Pourquoi une application web doit-elle utiliser un compte MariaDB restreint plutôt que root ?',
 'Un compte applicatif dédié applique le moindre privilège et limite l’impact d’une compromission.',
 'Limiter les privilèges accordés à l’application', 'Permettre à l’application de modifier les comptes système',
 'Désactiver les journaux MariaDB', 'Ouvrir automatiquement le port 3306 à Internet'),
(4, 'ADVANCED', 8, 'Quelle commande teste le VirtualHost site1.lab.local servi localement ?',
 'Le champ Host sélectionne le VirtualHost pendant que la requête va vers localhost.',
 'curl -H "Host: site1.lab.local" http://localhost', 'curl -H "Host: localhost" ssh://site1.lab.local',
 'a2ensite site1.lab.local http://localhost', 'php -v site1.lab.local'),

-- Day 5: legacy applications, secure data location, backup, and recovery.
(5, 'BEGINNER', 1, 'Quelle commande exporte la base training_app dans un fichier SQL ?',
 'mysqldump exporte la structure et les données vers un fichier SQL.',
 'mysqldump -u training_user -p training_app > backup.sql', 'mysql -u training_user -p training_app > backup.sql',
 'tar -czf backup.sql /var/www/site1', 'mysqlcheck training_app > backup.sql'),
(5, 'BEGINNER', 2, 'Quelle commande crée une archive gzip du site /var/www/site1 ?',
 'tar -czf crée une archive gzip et écrit le résultat dans le fichier indiqué.',
 'tar -czf site1-backup.tar.gz /var/www/site1', 'tar -xzf site1-backup.tar.gz /var/www/site1',
 'tar -tzf /var/www/site1', 'mysqldump /var/www/site1'),
(5, 'BEGINNER', 3, 'Que fait tar -xzf archive.tar.gz ?',
 'Les options x, z et f extraient une archive compressée gzip depuis le fichier indiqué.', 'Extrait une archive gzip',
 'Crée une archive gzip', 'Affiche les ports ouverts', 'Exporte une base MariaDB'),
(5, 'INTERMEDIATE', 4, 'Où Moodle doit-il stocker moodledata ?',
 'moodledata doit rester hors du DocumentRoot pour ne pas être servi comme contenu public.',
 'Hors du DocumentRoot, par exemple /var/moodledata', 'Dans /var/www/html', 'Dans /etc/apache2/sites-available',
 'Dans /var/log/apache2'),
(5, 'INTERMEDIATE', 5, 'Quelle commande restaure le dump backup.sql dans training_app ?',
 'La redirection < transmet le contenu SQL au client mysql.', 'mysql -u root -p training_app < backup.sql',
 'mysqldump -u root -p training_app < backup.sql', 'tar -xzf backup.sql -C /', 'mysql training_app > backup.sql'),
(5, 'INTERMEDIATE', 6, 'Quelle commande configure les permissions recommandées du dossier /var/moodledata ?',
 'Le mode 750 limite l’accès au propriétaire et au groupe autorisé.', 'sudo chmod 750 /var/moodledata',
 'sudo chmod 777 /var/moodledata', 'sudo chmod 644 /var/moodledata', 'sudo chmod 600 /var/www/html'),
(5, 'ADVANCED', 7, 'Pourquoi faut-il tester la restauration d’une sauvegarde ?',
 'Une sauvegarde n’est fiable que si ses données peuvent effectivement être restaurées.',
 'Pour prouver que les données sont récupérables', 'Pour supprimer le besoin de sauvegardes hors site',
 'Pour donner les droits root à l’application', 'Pour éviter de vérifier les journaux'),
(5, 'ADVANCED', 8, 'Où faut-il exécuter Ubuntu 16.04 pour ces exercices legacy ?',
 'Le guide impose une VM VirtualBox isolée et interdit son exposition en production publique.',
 'Dans une VM VirtualBox isolée', 'Sur un serveur public de production', 'Sur un pare-feu Internet exposé',
 'Dans le DocumentRoot Apache');

INSERT INTO quiz_questions(course_id, difficulty, prompt, explanation, part_no)
SELECT c.id, q.difficulty, q.prompt, q.explanation, 1
FROM _bootcamp_day_questions q
         JOIN _bootcamp_day_courses d ON d.day_no = q.day_no
         JOIN quiz_courses c ON c.title = d.title
WHERE NOT EXISTS (SELECT 1
                  FROM quiz_questions existing
                  WHERE existing.course_id = c.id
                    AND existing.difficulty = q.difficulty
                    AND existing.prompt = q.prompt);

CREATE TEMP TABLE _bootcamp_day_missing_answers AS
SELECT question.id AS question_id, q.correct, q.distractor1, q.distractor2, q.distractor3
FROM quiz_questions question
         JOIN quiz_courses c ON c.id = question.course_id
         JOIN _bootcamp_day_courses d ON d.title = c.title
         JOIN _bootcamp_day_questions q
              ON q.day_no = d.day_no AND q.difficulty = question.difficulty AND q.prompt = question.prompt
WHERE NOT EXISTS (SELECT 1 FROM quiz_answers answer WHERE answer.question_id = question.id);

INSERT INTO quiz_answers(question_id, answer_text, is_correct, position)
SELECT question_id, correct, 1, 0
FROM _bootcamp_day_missing_answers;
INSERT INTO quiz_answers(question_id, answer_text, is_correct, position)
SELECT question_id, distractor1, 0, 1
FROM _bootcamp_day_missing_answers;
INSERT INTO quiz_answers(question_id, answer_text, is_correct, position)
SELECT question_id, distractor2, 0, 2
FROM _bootcamp_day_missing_answers;
INSERT INTO quiz_answers(question_id, answer_text, is_correct, position)
SELECT question_id, distractor3, 0, 3
FROM _bootcamp_day_missing_answers;

DROP TABLE temp._bootcamp_day_missing_answers;
DROP TABLE temp._bootcamp_day_questions;
DROP TABLE temp._bootcamp_day_courses;
