-- Align Linux course metadata and add practical questions from the 5-day instructor bootcamp.
UPDATE quiz_courses
SET description='Bootcamp pratique de 5 jours (35 h, 30 % théorie / 70 % pratique) sur Ubuntu 16.04 : J1 fondamentaux, CLI et éditeurs ; J2 utilisateurs, permissions, APT, processus, systemd et cron ; J3 réseau, SSH, UFW, journaux et dépannage ; J4 Apache2, PHP 7.0, MariaDB 10.0 et VirtualHosts ; J5 WordPress/Moodle legacy, sauvegarde, restauration et projet final (100 points). Ubuntu 16.04 est réservé au laboratoire VirtualBox isolé ; jamais en production publique.',
    category='Bootcamp Linux · 5 jours'
WHERE title='Linux System Administration';

CREATE TEMP TABLE _bootcamp_questions (
  difficulty TEXT NOT NULL,
  seq INTEGER NOT NULL,
  prompt TEXT NOT NULL,
  explanation TEXT NOT NULL,
  correct TEXT NOT NULL,
  distractor1 TEXT NOT NULL,
  distractor2 TEXT NOT NULL,
  distractor3 TEXT NOT NULL,
  PRIMARY KEY(difficulty, seq)
);
INSERT INTO _bootcamp_questions VALUES
('BEGINNER',1,'Dans le laboratoire Ubuntu 16.04 du bootcamp, où se trouvent les configurations système ?','Le répertoire /etc contient les fichiers de configuration système.','/etc','/var','/home','/tmp'),
('BEGINNER',2,'Quelle commande affiche le répertoire de travail courant ?','pwd affiche le chemin du répertoire courant.','pwd','whoami','hostname','ls'),
('BEGINNER',3,'Quelle commande crée toute une arborescence de répertoires parents manquants ?','mkdir -p crée également les répertoires parents nécessaires.','mkdir -p','touch','rmdir','mv'),
('BEGINNER',4,'Dans Nano, quelle combinaison enregistre le fichier ?','Ctrl+O écrit le fichier ; Ctrl+X quitte Nano.','Ctrl+O','Ctrl+X','Ctrl+W','Ctrl+K'),
('BEGINNER',5,'Quel symbole termine généralement le prompt d’un utilisateur normal ?','$ indique un shell utilisateur normal ; # correspond à root.','$','#','>','%'),
('BEGINNER',6,'Quelle commande recherche les lignes contenant ERROR dans sample_log.txt ?','grep filtre les lignes correspondant au texte recherché.','grep ERROR sample_log.txt','find ERROR sample_log.txt','wc ERROR sample_log.txt','sort ERROR sample_log.txt'),
('BEGINNER',7,'Dans le laboratoire, quel environnement convient pour exécuter Ubuntu 16.04 ?','Le support impose une machine virtuelle VirtualBox isolée pour cette version en fin de vie.','Une VM VirtualBox isolée','Un serveur public connecté à Internet','Le poste de production de l’entreprise','Un compte partagé sans contrôle'),
('INTERMEDIATE',1,'Quel mode de permission permet au groupe de conserver l’appartenance de groupe sur les nouveaux fichiers d’un dossier partagé ?','Le bit setgid sur un répertoire fait hériter le groupe du répertoire.','chmod g+s','chmod 777','chmod u+x','chown root'),
('INTERMEDIATE',2,'Sur Ubuntu 16.04, quelle commande installe un paquet depuis les dépôts APT ?','apt-get install est la commande utilisée dans cet environnement de formation.','sudo apt-get install paquet','sudo dpkg -r paquet','sudo systemctl install paquet','sudo cron install paquet'),
('INTERMEDIATE',3,'Quelle commande affiche le statut d’un service SSH géré par systemd ?','systemctl status permet d’inspecter l’état du service.','systemctl status ssh','journalctl ssh --install','ufw status ssh','ps -install ssh'),
('INTERMEDIATE',4,'Quel outil configure le pare-feu présenté dans le laboratoire réseau ?','UFW est l’interface pare-feu utilisée dans le bootcamp.','ufw','cron','nano','apt-key'),
('INTERMEDIATE',5,'Quel fichier de configuration OpenSSH est modifié dans le laboratoire serveur ?','La configuration du démon SSH se trouve dans /etc/ssh/sshd_config.','/etc/ssh/sshd_config','/etc/hosts.allow','/var/log/auth.log','/etc/fstab'),
('INTERMEDIATE',6,'Quelle commande aide à analyser les journaux du système avec systemd ?','journalctl consulte le journal systemd.','journalctl','chmod','lsblk','crontab'),
('INTERMEDIATE',7,'Quelle commande planifie une tâche récurrente dans le laboratoire cron ?','crontab -e ouvre la table cron de l’utilisateur pour édition.','crontab -e','systemctl edit cron','apt-get cron','journalctl -e'),
('INTERMEDIATE',8,'Quelle commande du laboratoire vérifie les ports en écoute ?','ss permet d’inspecter les sockets et ports actifs.','ss -tuln','pwd -l','chmod -p','apt-get ports'),
('ADVANCED',1,'Quels composants composent la pile web legacy étudiée au Jour 4 ?','Le cours cible Apache2, PHP 7.0 et MariaDB 10.0 sous Ubuntu 16.04.','Apache2, PHP 7.0 et MariaDB 10.0','Nginx, PHP 8 et PostgreSQL','IIS, ASP.NET et SQL Server','Tomcat, Java et Oracle'),
('ADVANCED',2,'Quel est le rôle d’un VirtualHost Apache dans le laboratoire multi-sites ?','Un VirtualHost permet à Apache de servir des sites/configurations distincts sur le même serveur.','Associer un nom d’hôte à une configuration de site','Créer un utilisateur Linux','Chiffrer une sauvegarde SQL','Planifier une tâche cron'),
('ADVANCED',3,'Quelle commande valide la configuration Apache avant le dépannage du service ?','apache2ctl configtest détecte les erreurs de syntaxe de configuration.','sudo apache2ctl configtest','sudo php -l /etc/apache2','sudo mysqlcheck --repair apache2','sudo ufw configtest'),
('ADVANCED',4,'Quelle précaution est obligatoire pour les exercices Ubuntu 16.04 du bootcamp ?','La version legacy doit rester dans un laboratoire VirtualBox isolé, jamais exposée en production publique.','Utiliser uniquement une VM VirtualBox isolée','Exposer directement la VM sur Internet','Réutiliser la VM comme serveur public','Désactiver toutes les sauvegardes'),
('ADVANCED',5,'Quel outil sauvegarde la base MariaDB avant de l’archiver avec tar ?','mysqldump exporte la base SQL dans un fichier de sauvegarde.','mysqldump','journalctl','ss','chmod'),
('ADVANCED',6,'Quel est le total du projet final évalué au Jour 5 ?','Le projet final est noté sur 100 points.','100 points','35 points','70 points','5 points');

INSERT INTO quiz_questions(course_id,difficulty,prompt,explanation)
SELECT c.id,q.difficulty,q.prompt,q.explanation
FROM _bootcamp_questions q
JOIN quiz_courses c ON c.title='Linux System Administration'
WHERE NOT EXISTS(SELECT 1 FROM quiz_questions old WHERE old.course_id=c.id AND old.difficulty=q.difficulty AND old.prompt=q.prompt);

CREATE TEMP TABLE _bootcamp_missing_answers AS
SELECT q.id AS question_id,b.correct,b.distractor1,b.distractor2,b.distractor3
FROM quiz_questions q
JOIN quiz_courses c ON c.id=q.course_id AND c.title='Linux System Administration'
JOIN _bootcamp_questions b ON b.difficulty=q.difficulty AND b.prompt=q.prompt
WHERE NOT EXISTS(SELECT 1 FROM quiz_answers a WHERE a.question_id=q.id);
INSERT INTO quiz_answers(question_id,answer_text,is_correct,position)
SELECT question_id,correct,1,0 FROM _bootcamp_missing_answers;
INSERT INTO quiz_answers(question_id,answer_text,is_correct,position)
SELECT question_id,distractor1,0,1 FROM _bootcamp_missing_answers;
INSERT INTO quiz_answers(question_id,answer_text,is_correct,position)
SELECT question_id,distractor2,0,2 FROM _bootcamp_missing_answers;
INSERT INTO quiz_answers(question_id,answer_text,is_correct,position)
SELECT question_id,distractor3,0,3 FROM _bootcamp_missing_answers;
DROP TABLE _bootcamp_missing_answers;
DROP TABLE _bootcamp_questions;

