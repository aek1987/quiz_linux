DROP TABLE IF EXISTS _linux_extra_questions;
CREATE TEMP TABLE _linux_extra_questions
(
    lab_no      INTEGER NOT NULL,
    difficulty  TEXT    NOT NULL,
    prompt      TEXT    NOT NULL,
    explanation TEXT    NOT NULL,
    correct     TEXT    NOT NULL,
    distractor1 TEXT    NOT NULL,
    distractor2 TEXT    NOT NULL,
    distractor3 TEXT    NOT NULL,
    PRIMARY KEY (lab_no, difficulty, prompt)
);

INSERT INTO _linux_extra_questions
VALUES (5, 'BEGINNER', 'On Ubuntu, which directory is the usual default Apache document root?',
        'The default site commonly serves files from /var/www/html.', '/var/www/html', '/etc/apache2',
        '/var/log/apache2', '/home/apache'),
       (5, 'BEGINNER', 'Which Ubuntu command enables an Apache virtual host configuration?',
        'a2ensite enables a site from the sites-available directory.', 'sudo a2ensite example.conf',
        'sudo a2dissite example.conf', 'sudo a2enmod example.conf', 'sudo apache2ctl example.conf'),
       (5, 'INTERMEDIATE', 'Which command checks Apache configuration syntax before a reload?',
        'apache2ctl configtest reports syntax errors without restarting the service.', 'sudo apache2ctl configtest',
        'sudo apache2ctl restart --check', 'sudo a2ensite --test', 'sudo journalctl --syntax apache2'),
       (5, 'INTERMEDIATE', 'Which directive identifies the host name served by a virtual-host block?',
        'ServerName tells Apache which host name the virtual host handles.', 'ServerName', 'DocumentRoot', 'ErrorLog',
        'Listen'),
       (5, 'ADVANCED', 'Which command gracefully reloads Apache after a validated configuration change?',
        'A graceful reload applies configuration while allowing current requests to finish.',
        'sudo apache2ctl graceful', 'sudo apache2ctl kill', 'sudo a2dissite --reload', 'sudo systemctl mask apache2'),
       (5, 'ADVANCED', 'Where does the default Ubuntu Apache setup write its error log?',
        'The standard error log is /var/log/apache2/error.log.', '/var/log/apache2/error.log', '/etc/apache2/error.log',
        '/var/www/html/error.log', '/run/apache2/error.log'),
       (6, 'BEGINNER', 'Which tar option creates a gzip-compressed archive?',
        'The c, z, and f options create a gzip-compressed archive at the supplied file path.',
        'tar -czf backup.tar.gz folder/', 'tar -xzf backup.tar.gz', 'tar -tzf backup.tar.gz',
        'tar -rf backup.tar.gz folder/'),
       (6, 'BEGINNER', 'Which command-line utility is commonly used to export a MariaDB database to SQL?',
        'mysqldump writes database statements that can later be restored.', 'mysqldump', 'mysqladmin ping',
        'mariadb-check --repair', 'journalctl -u mariadb'),
       (6, 'INTERMEDIATE', 'How should an SQL dump be restored into an existing MariaDB database?',
        'The mysql client reads SQL statements from standard input.', 'mysql target_db < backup.sql',
        'mysqldump target_db < backup.sql', 'tar -xzf backup.sql target_db', 'mysqlcheck --export target_db'),
       (6, 'INTERMEDIATE',
        'Which command lists the files inside a gzip-compressed tar archive without extracting them?',
        'The t option lists archive contents; z reads gzip compression.', 'tar -tzf backup.tar.gz',
        'tar -czf backup.tar.gz', 'tar -xzf backup.tar.gz', 'gzip --delete backup.tar.gz'),
       (6, 'ADVANCED', 'Which practice helps detect a damaged backup archive before a restore is needed?',
        'Listing or testing the archive after creation verifies that it can be read.',
        'Run tar -tzf and check the exit status', 'Delete the source files immediately',
        'Rename the archive without opening it', 'Store the only copy on the same disk'),
       (6, 'ADVANCED', 'Why should a recovery exercise restore a backup into a separate test location?',
        'A separate restore check verifies recoverability while protecting the working system and source data.',
        'It verifies recovery without overwriting the live data', 'It makes the backup smaller',
        'It prevents file permissions from being saved', 'It removes the need to verify the archive');

INSERT INTO quiz_questions(course_id, difficulty, prompt, explanation)
SELECT c.id, q.difficulty, q.prompt, q.explanation
FROM _linux_extra_questions q
         JOIN quiz_courses c ON c.title = 'Linux System Administration'
WHERE NOT EXISTS(SELECT 1
                 FROM quiz_questions old
                 WHERE old.course_id = c.id
                   AND old.difficulty = q.difficulty
                   AND old.prompt = q.prompt);

DROP TABLE IF EXISTS _linux_extra_missing_answers;
CREATE TEMP TABLE _linux_extra_missing_answers AS
SELECT q.id AS question_id, x.correct, x.distractor1, x.distractor2, x.distractor3
FROM quiz_questions q
         JOIN quiz_courses c ON c.id = q.course_id AND c.title = 'Linux System Administration'
         JOIN _linux_extra_questions x ON x.difficulty = q.difficulty AND x.prompt = q.prompt
WHERE NOT EXISTS(SELECT 1 FROM quiz_answers a WHERE a.question_id = q.id);

INSERT INTO quiz_answers(question_id, answer_text, is_correct, position)
SELECT question_id, correct, 1, 0
FROM _linux_extra_missing_answers;
INSERT INTO quiz_answers(question_id, answer_text, is_correct, position)
SELECT question_id, distractor1, 0, 1
FROM _linux_extra_missing_answers;
INSERT INTO quiz_answers(question_id, answer_text, is_correct, position)
SELECT question_id, distractor2, 0, 2
FROM _linux_extra_missing_answers;
INSERT INTO quiz_answers(question_id, answer_text, is_correct, position)
SELECT question_id, distractor3, 0, 3
FROM _linux_extra_missing_answers;

DROP TABLE IF EXISTS _linux_extra_missing_answers;
DROP TABLE IF EXISTS _linux_extra_questions;
