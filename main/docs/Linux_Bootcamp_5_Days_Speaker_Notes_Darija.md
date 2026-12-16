# Linux Bootcamp — Guide de parole et de mémorisation

**Compagnon du support :** `Linux_Bootcamp_5_Days_Instructor.md`  
**Public :** étudiants débutants et intermédiaires  
**Voix conseillée :** darija algérienne pour expliquer, français ou anglais pour les termes techniques  
**Objectif :** parler naturellement sans lire les slides mot à mot

> Le texte en arabe est un script de départ. Remplace les exemples et expressions par ceux qui te ressemblent. Garde les
> termes techniques tels quels : ils seront utiles aux étudiants pour lire la documentation et les messages du terminal.

---

## 1. La carte à retenir avant de monter sur scène

### Le parcours des cinq jours

| Jour | Mot-clé                | Question à garder en tête                               | Résultat attendu                                |
|------|------------------------|---------------------------------------------------------|-------------------------------------------------|
| 1    | **نكتشف — Explorer**   | Où suis-je et comment je parle au système ?             | Se repérer dans Linux et utiliser la CLI        |
| 2    | **ننظّم — Organiser**  | Qui peut faire quoi ?                                   | Comptes, groupes, permissions, services, cron   |
| 3    | **نتّصل — Connecter**  | Comment accéder au serveur et diagnostiquer le réseau ? | IP, SSH, UFW, ports et journaux                 |
| 4    | **نخدمو — Servir**     | Comment une requête devient une page web ?              | Apache, PHP, MariaDB, VirtualHosts              |
| 5    | **نرجّعو — Restaurer** | Comment récupérer après une panne ?                     | Applications, sauvegardes, restauration, projet |

**Phrase-mémoire :** *Nكتشف، ننظّم، نتّصل، نخدمو، نرجّعو.*  
En français : **Explorer → Organiser → Connecter → Héberger → Restaurer.**

### La boucle pédagogique

Garde la même boucle chaque jour : **سؤال → فكرة → démonstration → labo → explication par l’étudiant**.

1. **سؤال — Ask:** ouvre par une question concrète, pas par une définition longue.
2. **فكرة — Explain:** présente une idée simple et son utilité en entreprise.
3. **Démonstration:** exécute une commande et verbalise ce que tu vérifies.
4. **Labo:** laisse les étudiants refaire, observer et corriger.
5. **Teach-back:** demande à un étudiant d’expliquer le résultat avec ses mots.

Cette boucle reprend le fil du support — concept, démo, pratique, bonnes pratiques, quiz — et donne une place forte aux
exercices et scénarios. La formation Linux
de [CESI Algérie](https://cesi-algerie.com/nos-formations-exup/administration-systeme-linux/) suit également un format
de cinq jours avec installation en VM, commandes, comptes, permissions, services, réseau, journaux et sauvegardes. Les
cours Linux pratiques proposés sur [Udemy](https://www.udemy.com/course/master-linux-administration/) mettent en avant
les labs, exercices, quiz et projets. Ici, ces idées servent de repères pédagogiques; le contenu technique reste celui
du support du bootcamp.

---

## 2. Ouverture générale — à répéter à voix haute

### Script d’accueil

> **السلام عليكم كامل، مرحبا بيكم في Bootcamp تاع Linux Administration.
> ** خلال خمسة أيام راح نمشيو خطوة بخطوة: نكتشفو النظام، نتعلمو نتحكمو في المستخدمين والصلاحيات، ندخلو للسيرفر عن طريق
> SSH،
> وبعدها نبنيو Web Stack ونتعلمو كيفاش نديرو Backup وRestore.  
> الهدف ماشي تحفظو commands برك.
> الهدف تفهمو **علاش** نستعملو command،
> **واش** لازم نتحققو منو، وكيفاش نتصرفو كي حاجة ما تخدمش. راح نشرح الفكرة، ندير Demo،
> ومن بعد كل واحد يطبق في VM تاعو.  
> سؤال صغير قبل ما نبدأو: شكون استعمل Linux من قبل، حتى لو غير في serveur ولا téléphone ولا cloud؟

### Cadre et sécurité — script court

> راح نخدمو على **Ubuntu 16.04 LTS** باش تكون البيئة موحّدة والـ labs يخدمو كامل بنفس الطريقة. بصح لازم نكونو واضحين:
> هذي نسخة قديمة ووصلت لنهاية الدعم الأمني. نستعملوها غير داخل **VirtualBox isolée** تاع التكوين، وما نخرجوهاش لسيرفر
> public ولا production. المهارات اللي نتعلموها — CLI, SSH, systemd, permissions, Apache — تبقى مهمة، أما النسخة نفسها ما
> تصلحش لخدمة جديدة على الإنترنت.

**À dire avant les commandes dangereuses :**

> أي أمر فيه `sudo`, `rm`, تعديل firewall ولا fichier config،
> نوقفو لحظة ونفهمو واش راح يبدل.
> نخدمو داخل VM،
> ونديرو **Snapshot** قبل التغييرات الكبيرة.
>

### كيف توزّع كل يوم

- افتح بـ **هدف اليوم** وجملة تربطه باليوم السابق.
- خذ سؤال من الطلاب، ثم اعرض الفكرة في أقل من دقيقتين.
- أثناء الـ **Demo** فكّر بصوت مسموع: «قبل ما نبدل، واش نتحقق؟ بعد ما نبدل، كيف نثبت؟»
- خلّي وقت معتبر للـ **hands-on labs**؛ لا تحوّل السبعة ساعات إلى محاضرة طويلة.
- اختم بـ **quiz قصير**، ثم اطلب من طالب يشرح فكرة أو command لزميله.

---

## 3. Jour 1 — Linux, CLI et repérage

### Carte mentale

**Terminal → Shell/Bash → chemins → fichiers → recherche → éditeurs → privilèges.**  
اليوم الأول: نتعلّموا نعرفو **وين رانا**، كيفاش نلقاو الحاجة، وكيفاش نعدلوها بلا ما نكسرو النظام.

### Lancement prêt à dire

> اليوم الأول راح يكون على الأساس: كيفاش نفهمو البيئة قبل ما ندخلو في administration. في serveur، غالباً ما تلقاش
> Desktop ولا souris؛ تلقى **Terminal** وتخدم بـ **Shell**. ما تقلقوش من الشاشة السوداء: كل command نديروها عندها هدف
> ونتيجة نقدروا نشوفوها.

**Question audience :** «وين تستعملو Linux في حياتكم اليومية بلا ما تنتبهو؟»  
Pistes : serveurs web, cloud, Android, routeurs, conteneurs.

### Script de présentation

> Linux مهم في **servers, Cloud وDevOps** لأنه stable، خفيف، قابل للـ automation، ويدعم العمل عن بعد بـ SSH. كاين
> توزيعات مختلفة: Ubuntu وDebian يستعملو `apt`; عائلة Red Hat تستعمل `dnf` أو `yum`; بصح اليوم نركزو على Ubuntu.  
> تذكرو الفرق بين **Terminal** و**Shell**: Terminal هو الواجهة اللي نكتب فيها، وBash هو البرنامج اللي يقرأ command
> ويشغلها. كي نشوفو `student@ubuntu16:~$`، `student` هو المستخدم، `ubuntu16` اسم الجهاز، `~` هو home directory، و`$` يعني
> user عادي. `#` يبيّن root، ولهذا ما نخدموش root طول الوقت.

### Démonstration — ماذا تقول وأنت تكتب

```bash
whoami
hostname
pwd
uname -r
lsb_release -a
free -h
df -h
```

> قبل installation ولا تعديل، نعرفو شكون رانا، اسم machine، version تاع النظام، واش بقى من RAM وdisk. ما نخمّموش؛ نتحققو
> بالأوامر.

ثم اربط المسارات بالاستعمال:

- `/etc` — configuration؛
- `/var/log` — logs؛
- `/var/www` — web files؛
- `/home/student` — مساحة المستخدم؛
- `/root` — home تاع root؛
- `/tmp` — ملفات مؤقتة؛
- `/proc` و`/sys` — معلومات النظام والنواة.

> Linux عندو root واحد اسمو `/`؛ ماكانش `C:` و`D:`. وزيد راه **case-sensitive**: `File.txt` و`file.txt` يقدرو يكونو زوج
> ملفات مختلفين.

### Command story — خليه مفهوم، ماشي قائمة حفظ

```bash
pwd                         # فين راني؟
cd /etc                     # روح لمسار مطلق
cd ~/projects               # ~ يعني home
mkdir -p ~/projects/webapp/{src,logs}
touch ~/projects/webapp/src/app.py
cp source.txt copy.txt
mv old.txt new.txt
find /etc -name '*.conf' 2>/dev/null
grep -i 'error' /var/log/syslog | tail -n 10
```

> `;` يشغل الأمر الثاني حتى لو الأول فشل؛ `&&` يكمل غير إذا نجح الأول؛ `||` يخدم إذا الأول فشل؛ و`|` يبعث output تاع
> command للأخرى. دايماً قبل `rm` نراجعو المسار بـ `pwd` و`ls`.

### Nano et Vim — phrase d’ancrage

> في Nano ندخلو ونكتبو مباشرة: `Ctrl+O` نحفظو و`Ctrl+X` نخرجو. في Vim لازم نتفكرو modes: `i` باش نكتبو، `Échap` نرجعو
> Normal، `:wq` نحفظو ونخرجو، و`:q!` نخرجو بلا save. كي تنساو، ما تضربوش clavier عشوائياً؛ وقفوا، رجعوا لـ `Échap`، ومن
> بعد اختاروا الأمر.

### Sécurité à répéter

> نخدمو بـ user normal، ونستعملو `sudo` غير للعملية اللي تحتاج صلاحيات. ما نديروش `chmod 777` ولا `rm -rf` بلا ما نفهمو
> الهدف. قبل ما نبدلو `/etc` نديرو نسخة، مثلاً `sudo cp fichier fichier.bak`.

### Faire parler le labo

قول للطلاب: «ما تكتفوش تنفذو. بعد كل command قولولي: واش توقعتو؟ واش خرج؟ وإذا ما خرجش، أول حاجة نتحققو منها واش هي؟»  
ركّز على Labs 1–6: inspection, arborescence, fichiers, `find/grep`, Nano/Vim, chemin relatif مقابل مطلق.

### Mini-quiz — réponses de mémoire

- الدليل الحالي؟ `pwd`.
- ملفات configuration؟ `/etc`.
- حفظ Nano؟ `Ctrl+O`.
- خروج Vim بلا حفظ؟ `:q!`.
- `mkdir -p`؟ ينشئ المجلدات الأب إذا ماكانوش.
- `grep error` ما لقاهاش لأن النص `ERROR`؟ استعمل `grep -i`.
- `$` مقابل `#`؟ user normal مقابل root.

### Fermeture et transition

> اليوم تعلمنا نتحققو من النظام، نلقاو الملفات، نستعملو pipes وgrep، ونعدلو ملفات بـ Nano وVim. غدوة نسقسو سؤال جديد:
> إذا كانو بزاف مستخدمين في نفس السيرفر، كيفاش نعطيو لكل واحد غير الصلاحيات اللي يحتاجها؟

**Mémo en 5 mots :** `whoami → pwd → /etc → grep → sudo`.

---

## 4. Jour 2 — Utilisateurs, permissions et services

### Carte mentale

**Qui ? → Quel groupe ? → Quels droits ? → Quel paquet ? → Quel service ? → Quand l’automatiser ?**

### Lancement prêt à dire

> البارح تعلمنا نتحركو في Linux. اليوم نتعلمو كيفاش ننظمو العمل كي يكون عندنا team ومجموعة services. في serveur، ماشي كل
> واحد لازم يكون root، وماشي أي واحد يقدر يشوف ولا يبدل كل fichier.

**Question audience :** «إذا درنا `chmod 777` باش نصلحو مشكل dossier partagé، واش الخطر؟»  
Piste : أي مستخدم يقدر يكتب، يبدل، أو يمسح؛ الحل الصحيح هو group وpermissions مناسبة.

### Script de présentation

> كل compte عندو **UID**، وكل groupe عندو **GID**. `root` هو UID 0، كاين system users كيما `www-data`، وكاين users
> عاديين. كل user عندو primary group ويقدر يكون عضو في supplementary groups. نستعملو `adduser` للإنشاء، `id` و`groups`
> للتحقق، و`usermod -aG` للإضافة بدون ما نحيوه من المجموعات الأخرى.

```bash
sudo adduser alice
sudo groupadd devteam
sudo usermod -aG devteam alice
id alice
getent group devteam
```

> `sudo` يسمح للمستخدم المخوّل ينفذ command إدارية مع trace. وإذا نحتاجو نعدلو sudoers، نستعملو `visudo` لأنه يراجع
> syntax قبل الحفظ.

### Permissions — قصة 4، 2، 1

> نقراو permissions بثلاث classes: **User, Group, Others**. وداخل كل class: `r=4` قراءة، `w=2` كتابة، `x=1` تنفيذ أو
> دخول للدليل. نجمعوهم: `7=rwx`, `5=r-x`, `0=---`. مثال `750` يعني المالك كامل الحقوق، المجموعة تقرأ وتنفذ، والآخرون ما
> عندهم والو.

احكي الأمثلة بدل ما تقرا جدول:

- `755` للمجلد أو executable script حسب الحاجة؛
- `644` لملف web عادي؛
- `600` لسر أو private key؛
- `2770` لمجلد مشترك: `2` يفعّل **setgid** باش الملفات الجديدة ترث group تاع المجلد.

```bash
sudo chown root:devteam /srv/project
sudo chmod 2770 /srv/project
sudo -u alice touch /srv/project/test.txt
ls -ld /srv/project
```

### APT, processus, systemd, cron

> `apt-get update` يحدّث package index؛ ماشي نفس الشيء كيما `upgrade` اللي يحدّث الحزم المركبة. `install` يركب package،
> و`remove` أو `purge` ينحيه.

```bash
sudo apt-get update
sudo apt-get install -y tree
dpkg -l | grep tree
```

> Process هو programme راه يخدم وعندو PID. `ps` يعطينا snapshot، و`top` يورينا الحالة live. كي نحبسو process، نبدأو بـ
`kill -15` باش يخرج clean؛ `kill -9` غير إذا ما استجابش.

> مع **systemd** نفرقو بين تشغيل الخدمة الآن وتشغيلها تلقائياً عند boot. `start` الآن؛ `enable` عند الإقلاع؛
`enable --now` يدير الاثنين. `reload` يعاود يقرا configuration بلا restart كامل إذا الخدمة تدعمه، و`restart` يوقف ويرجع
> يشغل.

```bash
sudo systemctl status ssh
sudo systemctl enable --now ssh
systemctl --failed
```

> **Cron** يبرمج مهمة باستعمال خمسة خانات: minute, hour, day of month, month, day of week. نستعملو paths absolus لأن
> cron ما يعرفش دايماً current directory ولا نفس `PATH` تاع terminal.

```cron
0 2 * * * /usr/local/bin/backup_home.sh
```

### Faire parler le labo

> في dossier المشترك، ما نحلّوش كلشي للناس. نعيّنو group، نضبطو `2770`، ومن بعد نخليو user من المجموعة ينشئ ملف. شوفو
> group تاع الملف الجديد؛ هنا نتأكدو بلي setgid خدم.

ركّز على Labs 1–7: users/groups، dossier partagé، permissions، APT، process، SSH service، cron backup.

### Mini-quiz — réponses de mémoire

- نضيف `bob` ونحافظ على مجموعاته؟ `usermod -aG`.
- `rwxr-x---`؟ `750`.
- تحديث index APT؟ `apt-get update`.
- علاش `kill -15` قبل `-9`؟ نعطيو للبرنامج فرصة يوقف clean.
- `systemctl enable ssh` يشغّل الخدمة الآن؟ لا، فقط عند boot.
- `2` في `2770`؟ setgid وgroup inheritance.
- command ما تخدمش في cron؟ شوف absolute paths، cron service، logs والpermissions.

### Fermeture et transition

> اليوم نظمنا الهوية والـ access، ركّبنا packages، وتعلمنا نتحكمو في services وjobs. غدوة نربطو هاد السيرفر بالشبكة
> ونشوفو كيفاش ندخلو ليه بأمان من بعيد بلا ما نطيحو firewall على راسنا.

**Mémo en 6 mots :** `users → groups → rwx → apt → systemd → cron`.

---

## 5. Jour 3 — Réseau, SSH, UFW et logs

### Carte mentale

**Adresse → route → DNS → port → SSH → firewall → journal.**  
إذا serveur ما يجاوبش، نشخّصو بهذا الترتيب وما نبدأوش بـ reboot.

### Lancement prêt à dire

> اليوم راح نشوفو السيرفر من برا: واش هي IP تاعو؟ واش هي ports اللي يسمع عليهم؟ وكيفاش ندخلو عن بعد؟ كي SSH ما يخدمش، ما
> نطفيوش firewall مباشرة وما نديروش reboot كأول حل. نجمعو معلومات ونمشيو من الأساسيات للأسباب المحتملة.

**Question audience :** «SSH ما يجاوبش. أول حاجة تتحققو منها قبل reboot واش هي؟»  
Pistes : IP، route، DNS/connection، service `ssh`، port 22، UFW، logs.

### Script réseau

> كل serveur عندو IP، interface، route، وports. `ip addr` يشوف interfaces/IP؛ `ip route` يشوف الطريق نحو الشبكات؛ `dig`
> ولا `nslookup` يختبرو DNS؛ `ss -tulpn` يورّي ports اللي راهي listening. لازم نفرقو بين ping ناجح وبين service يخدم: ping
> وحدو ما يثبتش بلي Apache ولا SSH راه يقبل connexions.

```bash
ip addr
ip route
hostname -I
dig ubuntu.com +short
sudo ss -tulpn
```

**Ports à associer:** `22 SSH`, `53 DNS`, `80 HTTP`, `443 HTTPS`, `3306 MariaDB`.  
قول: «الport هو الباب؛ كل service عندها باب معروف. نفتح غير الأبواب اللي نحتاجوهم.»

### SSH et sécurité

> SSH هو اتصال chiffré لإدارة serveur عن بعد. في key authentication عندنا زوج مفاتيح: **private key** تبقى عند صاحبها
> وما تتبعثش؛ **public key** ننسخوها للserveur. نولدو `Ed25519`، نستخدمو `ssh-copy-id`، ونحافظو على private key بـ
> permissions `600`.

```bash
ssh-keygen -t ed25519
ssh-copy-id student@IP_VM
ssh student@IP_VM
sudo sshd -t
```

> قبل restart لخدمة SSH، نتحققو من configuration بـ `sshd -t`. غلط صغير في config يقدر يسكر علينا الباب، لهذا validation
> قبل restart.

### UFW — قاعدة لا تنساها

> UFW هو firewall بسيط للتحكم في incoming traffic. قبل ما نفعلوه، نسمحو لـ SSH وإلا نقدروا نمنعو رواحنا من الدخول. من
> بعد نفتح HTTP وHTTPS إذا نحتاجوهم، وما نعرضوش MariaDB port `3306` على Internet.

```bash
sudo ufw allow OpenSSH
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw enable
sudo ufw status verbose
```

### Logs et méthode de diagnostic

> كي service تفشل، logs يعاونونا نفهمو علاش. `journalctl -u ssh` خاص بالخدمة؛ `journalctl -f` متابعة live؛ `dmesg`
> للأحداث من kernel. ونشوفو resources: `df -h` للdisk، `free -h` للmemory، `top` للprocesses.

```bash
journalctl -u ssh -n 20
journalctl -f
dmesg | tail -n 20
df -h
free -h
```

**Démarche SSH en panne:** IP correcte؟ route/DNS؟ service active؟ port correct؟ UFW يسمح؟ `sshd -t` ينجح؟ واش يقول
`journalctl`؟  
ديرها كحوار مع الطلاب: «ما نبدلو والو حتى يكون عندنا hypothesis ودليل.»

### Faire parler le labo

الطلاب يفتشو IP وroute وDNS؛ يجهزو SSH بين VM؛ يركبو key؛ يفتحو UFW بأمان؛ يراجعو ports وlogs؛ وفي آخر challenge يشخصو
SSH config broken. خليهم يعطيو **السبب والدليل والإصلاح والتحقق**، ماشي command برك.

### Mini-quiz — réponses de mémoire

- ports listening؟ `ss -tulpn`.
- MariaDB؟ `3306`.
- نسخ public key؟ `ssh-copy-id`.
- علاش `ufw allow OpenSSH` قبل `enable`؟ باش ما نسكروش SSH على رواحنا.
- validation SSH config؟ `sudo sshd -t`.
- Apache logs live؟ `journalctl -u apache2 -f`.
- `/` عامر 100%؟ الكتابة تتعطل، services تقدر تطيح، وlogs/database تتأثر.

### Fermeture et transition

> اليوم عرفنا نشوفو الشبكة والports، ندخلو بـ SSH key، ونستعملو UFW بلا ما نفتح كلشي. عندنا الآن الأبواب 80 و443؛ غدوة
> نشوفو واش يصرا وراهم: Apache، PHP وMariaDB.

**Mémo en 6 mots :** `IP → route → port → SSH → UFW → logs`.

---

## 6. Jour 4 — Apache, PHP, MariaDB et VirtualHosts

### Carte mentale

**Browser → Apache → PHP → MariaDB → réponse.**  
في dépannage: **symptôme → log → cause → correction → test**.

### Lancement prêt à dire

> البارح فتحنا الأبواب تاع web server. اليوم نتبعو request من navigateur حتى ترجع page. ما نحفظوش LAMP كحروف برك؛ نفهمو
> الدور تاع كل composant وكيفاش نتأكدو بلي كل واحد يخدم.

**Question audience :** «علاش ما نستعملوش MariaDB `root` داخل configuration تاع website؟»  
Piste : لو التطبيق تسرق، root يعطيه وصول واسع لكل قواعد البيانات؛ نستعملو user مخصص بأقل privileges.

### Script LAMP

> المتصفح يرسل HTTP request نحو Apache في port 80 أو HTTPS في 443. Apache يقدر يبعث ملفات static كما HTML، أو يمرر PHP
> إلى runtime. PHP يتصل بـ MariaDB محلياً على `3306` باستعمال user محدود، وبعدها Apache يرجّع response للمتصفح. هكذا كل
> طبقة عندها مسؤولية واضحة.

### Démonstration d’installation

```bash
sudo apt-get update
sudo apt-get install -y apache2
sudo systemctl enable apache2
sudo systemctl start apache2
sudo apache2ctl configtest
curl -I http://localhost
```

> `DocumentRoot` الافتراضي هو `/var/www/html`. Configurations في `/etc/apache2/`، وlogs في `/var/log/apache2/`. قبل أي
> reload، نديرو `apache2ctl configtest`.

تثبيت الطبقات الأخرى:

```bash
sudo apt-get install -y php libapache2-mod-php php-mysql
sudo apt-get install -y mariadb-server
sudo systemctl status apache2 mariadb
```

> نركبو service ونثبتو status، ثم نديرو test صغير. ما نخليوش `phpinfo()` مكشوف public لأنه يقدر يفضح version، paths
> ومعلومات على البيئة.

### MariaDB user et VirtualHosts

> للتطبيق ننشؤو database وuser خاص بالتطبيق، password قوي، ونعطيوه rights على database المطلوبة فقط. ما نكتبوش كلمة مرور
> في العرض ولا في ملف public.

> VirtualHost يسمح لنفس Apache يخدم أكثر من site. كل site عندها `ServerName`, `DocumentRoot`, قواعد `<Directory>` وlogs.
> الملفات تتحضر في `sites-available`، ونفعّلو المطلوب بـ `a2ensite`. من بعد `configtest`, ثم reload، ثم نجربو Host header.

```bash
sudo a2ensite site1.conf
sudo apache2ctl configtest && sudo systemctl reload apache2
curl -H 'Host: site1.lab.local' http://localhost
```

### 403 مقابل 500 — احكيها كحالة support

> إذا شفنا **403 Forbidden**، Apache وصل للsite بصح access ممنوع: نراجعو permissions و`Require all granted`. إذا شفنا *
*500 Internal Server Error**، التطبيق أو PHP أو database connection راهي فيها مشكلة. أول دليل نشوفوه هو `error.log`؛ ما
> نبدلوش permissions بـ 777 وما نعاودوش restart عمياني.

```bash
tail -n 20 /var/log/apache2/error.log
sudo apache2ctl configtest
ls -ld /var/www/site1
```

### Faire parler le labo

قسّمها إلى نجاحات صغيرة: صفحة Apache `200 OK`، صفحة HTML، PHP version، DB connection، VirtualHosts اثنين، ثم عطل 403
و500. بعد كل تجربة اسأل: «شنو الدليل اللي يثبت بلي layer هذي خدامة؟»

### Mini-quiz — réponses de mémoire

- اختبار syntaxe Apache؟ `apache2ctl configtest`.
- ملفات VHost قبل التفعيل؟ `/etc/apache2/sites-available`.
- `phpinfo()` public؟ يكشف تفاصيل البيئة.
- تفعيل VirtualHost؟ `a2ensite`.
- اتصال التطبيق كـ MariaDB root؟ لا، user خاص ومحدود.
- 403؟ permissions أو access rules.
- 500؟ أولاً Apache/PHP error log، ثم التطبيق وDB.

### Fermeture et transition

> اليوم ركبنا Web Stack وتعلمنا request flow وVirtualHosts. بصح إذا disk يطيح ولا file يتمسح، الموقع يوقف حتى لو
> configuration صحيحة. غدوة نختمو بالـ backup والـ restore، وبعدها تطبقو الصورة كاملة في projet.

**Mémo en 6 mots :** `HTTP → Apache → PHP → DB → logs → test`.

---

## 7. Jour 5 — Applications legacy, backup, restore et projet final

### Carte mentale

**Application → données → backup → test restore → projet → expliquer.**

### Lancement prêt à dire

> وصلنا لليوم الخامس. ما يكفيش نقولو “عندي backup”. لازم نقدروا نثبتو بلي نقدروا نرجعو البيانات والخدمة. اليوم نشوفو
> تطبيقات legacy داخل lab، نحفظو database والملفات، ونديرو restore. وفي المشروع النهائي راح تجمعو المهارات كامل.

**Question audience :** «إذا disk يطيح الليلة، كيفاش نثبتو اليوم بلي backup تاع البارح صالح؟»  
الجواب المنتظر: نجربو restoration في بيئة test ونتحققو من البيانات والخدمة.

### WordPress/Moodle — إطار آمن

> Ubuntu 16.04 فيه PHP 7.0 وMariaDB 10.0؛ لهذا نخدمو بإصدارات متوافقة داخل lab isolé فقط. WordPress يحتاج Apache وPHP
> وMariaDB وconfiguration صحيحة. في Moodle، `moodledata` لازم يكون خارج `DocumentRoot`، مثلاً `/var/moodledata`، باش ما
> يكونش قابل للتحميل من المتصفح. ما ننشروش هاد stack legacy على public Internet.

### Backup/restore — النص اللي لازم يثبت

> نحفظو ثلاث حاجات: database، application files، وconfiguration. `mysqldump` يخرج SQL dump؛ `tar -czf` ينشئ archive؛ و
`tar -xzf` يفك archive. لكن الأهم: backup ما نعتبروهش ناجح حتى نجربو restoration.

```bash
mysqldump -u training_user -p training_app > ~/training_backup.sql
tar -czf ~/site1_backup.tar.gz /var/www/site1
```

> نحافظو على نسخة خارج نفس disk، وإذا البيانات حساسة نشفروها. نفكرو في 3-2-1 كقاعدة عامة: أكثر من نسخة، على أكثر من
> وسيط، ونسخة خارج الموقع. ونختبرو restore في مكان آمن قبل الاستعمال الحقيقي.

```bash
sudo tar -xzf ~/site1_backup.tar.gz -C /
mysql -u root -p training_app < ~/training_backup.sql
curl -H 'Host: site1.lab.local' http://localhost
```

**تنبيه للمدرب:** أمر restore يبدل ملفات/قاعدة بيانات. اشرحه على VM أو مجلد test، ولا تنفذه على بيانات حقيقية للطلاب.

### Présenter le projet final

> المشروع على 100 نقطة، والعمل فردي على VM نظيفة. ما نقيّموش الحفظ وحده: نقيّمو الخدمة، الأمان، التشخيص، وقدرتكم تشرحوا
> الاختيارات. إذا command فشلت، ماشي نهاية العالم؛ ورّوني كيفاش تشخصو، تصلحو، وتتحققو.

| Partie                                           | Points | Indice oral                    |
|--------------------------------------------------|-------:|--------------------------------|
| Inspection, users/groups, dossier partagé `2770` |     15 | نعرف النظام وننظم الوصول       |
| Apache, PHP, MariaDB, DB user محدود              |     20 | نركب stack بلا root applicatif |
| زوج VirtualHosts خدامين                          |     20 | نختبر كل hostname              |
| SSH key وUFW                                     |     15 | remote access آمن بلا lockout  |
| تشخيص service مكسورة باستعمال logs               |     15 | دليل قبل التغيير               |
| Backup/restore وشرح EOL                          |     15 | نرجّع ونشرح حدود Ubuntu القديم |

### Mini-quiz — réponses de mémoire

- تصدير database؟ `mysqldump`.
- وين نحطو `moodledata`؟ خارج `DocumentRoot`.
- `tar -xzf`؟ استخراج archive gzip.
- علاش Ubuntu 16.04 ما يصلحش public server جديد؟ وصل لنهاية الدعم الأمني.
- كيف نثبت backup؟ Restore تجريبي + تحقق من الملفات وdatabase والخدمة.

### Clôture du bootcamp — script final

> خلال هاد الأيام مشينا من `pwd` وCLI حتى Apache وdatabase وbackup. الأهم من commands هو المنهج: نلاحظو، نفهمو، نغيرو
> بأقل صلاحيات، نتحققو بالـ logs والاختبارات، ونحضرو طريقة restore. تقدروا تنساو option؛ عادي، documentation موجودة. بصح
> لازم تعرفو كيفاش تبحثو، كيفاش تتحققو، وكيفاش ما تعرضوش النظام للخطر. بالتوفيق في المشروع، وخلّيو السؤال دائماً: **واش هو
الدليل بلي الحل خدم؟**

**Mémo en 5 mots :** `Legacy → Backup → Restore → Projet → Preuve`.

---

## 8. Fiche de poche — إذا ضاع منك الخيط

### Démarche de dépannage universelle

1. **سمّي العرض:** واش بالضبط ما يخدمش؟
2. **حدد الطبقة:** filesystem, permission, process, service, network, application, database.
3. **اجمع دليل:** `status`, `ss`, `journalctl`, `error.log`, `df`, `free`.
4. **بدّل حاجة وحدة:** ما تديرش خمس تغييرات مرة وحدة.
5. **تحقق من النتيجة:** command ناجحة؟ service active؟ response 200؟ البيانات موجودة؟
6. **فسّر:** خلي الطالب يقول السبب، الإصلاح، والدليل.

### Phrases de relance pour la salle

- «قبل ما نكتبو الأمر، واش نتوقعو النتيجة؟»
- «شنو الدليل اللي عطاهولنا النظام؟»
- «واش الفرق بين command نجحت وبين الخدمة فعلاً خدامة؟»
- «نقدروا نصلحوها بصلاحيات أقل؟»
- «إذا restart ما حلّش المشكل، وين نروحو من بعد؟»
- «تقدر تشرحها لزميلك بلا ما تعاود تقرا slide؟»

### Prononciation rapide des commandes

- `chmod` — “change mode”; `chown` — “change owner”.
- `grep` — قول “grep”; وظيفتها تبحث في النص.
- `systemctl` — system control; تتحكم في services.
- `journalctl` — journal control; تقرا systemd logs.
- `ss -tulpn` — sockets listening؛ ما تخلطهاش مع `ip addr`.
- `mysqldump` — database export؛ `tar` — archive files.

### Avant le cours — répétition en 12 minutes

1. **دقيقتان:** قول خريطة الأيام الخمسة بلا ما تشوف للورقة.
2. **خمس دقائق:** احكي opening تاع اليوم وtransition تاع البارح.
3. **ثلاث دقائق:** اشرح command واحدة وفسّر output المتوقع.
4. **دقيقتان:** جاوب على سؤال audience وعلى quiz واحد.

إذا تذكرت **الفكرة، المثال، سؤال الطلاب، والتحقق**، تقدر تكمل الشرح حتى لو نسيت جملة من السكريبت.

---

## 9. Références de préparation

- Support de référence local : `../../../Linux_Bootcamp_5_Days_Instructor.md` (Markdown converti depuis le PPTX).
- [CESI Algérie — Administration système Linux](https://cesi-algerie.com/nos-formations-exup/administration-systeme-linux/) —
  inspiration pour le format de cinq jours et l’enchaînement administration, réseau et sauvegardes.
- [Udemy — Linux Administration: The Complete Linux Bootcamp](https://www.udemy.com/course/master-linux-administration/) —
  inspiration de format pour associer concepts, labs, quiz, défis et projet. Aucun texte de cours n’a été repris.

