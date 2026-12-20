/* Lab administration, activation and olympiad ranking for the LearnSpace app. */
const baseRefreshData = window.refreshData;
const baseCourseCard = window.courseCard;
const baseAction = window.action;
const baseNavItems = window.navItems;
const baseRender = window.render;
const simulationRunKey = 'learnspace-simulation-run-id';
let simulationResult = null;
let loadingSimulationRun = false;
let databaseInfo = null;
let databaseInfoLoaded = false;
let loadingDatabaseInfo = false;
let databaseStatus = null;
const RESULTS_REFRESH_INTERVAL_MS = 30000;
const resultsFilters = {courseId: '', labId: ''};
let resultsRows = [];
let resultsLoading = false;
let resultsError = null;
let resultsLastUpdated = null;
let resultsRefreshTimer = null;
let resultsRequestToken = 0;
let resultsPageActive = false;

function questionPrompt(question) {
  try {
    const values = JSON.parse(question?.promptTranslations || '{}');
    return values[language] || question?.prompt || '';
  } catch { return question?.prompt || ''; }
}

Object.assign(translations, {
  'Answer all questions before submitting the quiz.': {fr: 'Répondez à toutes les questions avant d’envoyer le quiz.', ar: 'أجب عن جميع الأسئلة قبل إرسال الاختبار.'},
  'Go to unanswered question': {fr: 'Aller à la question sans réponse', ar: 'انتقل إلى السؤال بلا إجابة'},
  'Select a valid answer for each question.': {fr: 'Choisissez une réponse valide pour chaque question.', ar: 'اختر إجابة صالحة لكل سؤال.'},
  'Manage modules': {fr: 'Gérer les modules', ar: 'إدارة المختبرات'},
  'Lab': {fr: 'Lab', ar: 'القسم'},
  'Labs': {fr: 'Labs', ar: 'الأقسام'},
  'Add lab': {fr: 'Ajouter un module', ar: 'إضافة قسم'},
  'Activate': {fr: 'Activer', ar: 'تفعيل'},
  'Deactivate': {fr: 'Désactiver', ar: 'إلغاء التفعيل'},
  'Active': {fr: 'Actif', ar: 'نشط'},
  'Locked': {fr: 'Verrouillé', ar: 'مقفل'},
  'Start / retake': {fr: 'Commencer / refaire', ar: 'ابدأ / أعد'},
  'Completed': {fr: 'Terminé', ar: 'مكتمل'},
  'questions': {fr: 'questions', ar: 'أسئلة'},
  'Gold': {fr: 'Or', ar: 'ذهبية'},
  'Silver': {fr: 'Argent', ar: 'فضية'},
  'Bronze': {fr: 'Bronze', ar: 'برونزية'},
  'Student simulation': {fr: 'Simulation e', ar: 'محاكاة الطلاب'},
  'Generate 10 students': {fr: 'Générer 10 étudiants', ar: 'إنشاء 10 طلاب'},
  'Reset simulated student data': {fr: 'Réinitialiser les données simulées', ar: 'إعادة ضبط بيانات المحاكاة'},
  'Simulation standings': {fr: 'Classement de la simulation', ar: 'ترتيب المحاكاة'},
  'The simulation creates ten student accounts and completed quiz attempts in the database.': {
    fr: 'La simulation crée dix comptes étudiants et des tentatives terminées dans la base de données.',
    ar: 'تنشئ المحاكاة عشرة حسابات طلاب ومحاولات اختبار مكتملة في قاعدة البيانات.'
  },
  'Reset removes only the accounts, attempts, and answers created by this simulation run.': {
    fr: 'La réinitialisation supprime uniquement les comptes, tentatives et réponses créés par cette simulation.',
    ar: 'تحذف إعادة الضبط الحسابات والمحاولات والإجابات التي أنشأتها هذه المحاكاة فقط.'
  },
  'Completion time': {fr: 'Temps de complétion', ar: 'زمن الإكمال'},
  'Mark comparison': {fr: 'Comparaison des notes', ar: 'مقارنة العلامات'},
  'Time comparison': {fr: 'Comparaison des temps', ar: 'مقارنة الأوقات'},
  'Top finishers': {fr: 'Meilleurs résultats', ar: 'أفضل النتائج'},
  'Answer review': {fr: 'Correction des réponses', ar: 'مراجعة الإجابات'},
  'Review each question and learn from the correct answer.': {
    fr: 'Revoyez chaque question et découvrez la bonne réponse.',
    ar: 'راجع كل سؤال وتعرّف على الإجابة الصحيحة.'
  },
  'Correct': {fr: 'Correcte', ar: 'صحيحة'},
  'Review needed': {fr: 'À revoir', ar: 'تحتاج إلى مراجعة'},
  'Your place': {fr: 'Votre place', ar: 'ترتيبك'},
  'Podium': {fr: 'Podium', ar: 'منصة التتويج'},
  'Database': {fr: 'Base de données', ar: 'قاعدة البيانات'},
  'Database management': {fr: 'Gestion de la base de données', ar: 'إدارة قاعدة البيانات'},
  'Download a consistent SQLite backup or upload a replacement database file.': {
    fr: 'Téléchargez une sauvegarde SQLite cohérente ou importez un nouveau fichier de base de données.',
    ar: 'نزّل نسخة احتياطية متماسكة من SQLite أو ارفع ملف قاعدة بيانات بديل.'
  },
  'Storage': {fr: 'Stockage', ar: 'التخزين'},
  'Active database': {fr: 'Base active', ar: 'قاعدة البيانات النشطة'},
  'File name': {fr: 'Nom du fichier', ar: 'اسم الملف'},
  'File size': {fr: 'Taille du fichier', ar: 'حجم الملف'},
  'Last modified': {fr: 'Dernière modification', ar: 'آخر تعديل'},
  'Refresh info': {fr: 'Actualiser', ar: 'تحديث المعلومات'},
  'Backup & download': {fr: 'Sauvegarde et téléchargement', ar: 'النسخ الاحتياطي والتنزيل'},
  'Export a clean snapshot of the active SQLite database directly to your browser.': {
    fr: 'Exportez une copie propre de la base SQLite active directement dans votre navigateur.',
    ar: 'صدّر نسخة نظيفة من قاعدة بيانات SQLite النشطة مباشرة عبر المتصفح.'
  },
  'Download SQLite file': {fr: 'Télécharger le fichier SQLite', ar: 'تنزيل ملف SQLite'},
  'Preparing download…': {fr: 'Préparation du téléchargement…', ar: 'جارٍ تجهيز التنزيل…'},
  'Database downloaded.': {fr: 'Base de données téléchargée.', ar: 'تم تنزيل قاعدة البيانات.'},
  'Upload & replace': {fr: 'Importer et remplacer', ar: 'رفع واستبدال'},
  'Select a SQLite file (.sqlite, .db, .sqlite3)': {
    fr: 'Choisissez un fichier SQLite (.sqlite, .db, .sqlite3)',
    ar: 'اختر ملف SQLite (.sqlite, .db, .sqlite3)'
  },
  'A safety backup of the current database is created automatically before replacement.': {
    fr: 'Une sauvegarde de sécurité de la base actuelle est créée automatiquement avant le remplacement.',
    ar: 'يتم إنشاء نسخة احتياطية من قاعدة البيانات الحالية تلقائيًا قبل الاستبدال.'
  },
  'Upload and replace database': {fr: 'Importer et remplacer la base', ar: 'رفع واستبدال قاعدة البيانات'},
  'Uploading…': {fr: 'Importation en cours…', ar: 'جارٍ الرفع…'},
  'Replace the active SQLite database? A backup of the current database will be saved first.': {
    fr: 'Remplacer la base SQLite active ? Une sauvegarde de la base actuelle sera d’abord enregistrée.',
    ar: 'استبدال قاعدة بيانات SQLite النشطة؟ سيتم حفظ نسخة احتياطية من القاعدة الحالية أولًا.'
  },
  'Database replaced successfully.': {fr: 'Base de données remplacée avec succès.', ar: 'تم استبدال قاعدة البيانات بنجاح.'},
  'Backup saved:': {fr: 'Sauvegarde enregistrée :', ar: 'تم حفظ النسخة الاحتياطية:'},
  'Download and upload are only available for file-based SQLite databases.': {
    fr: 'Le téléchargement et l’importation sont disponibles uniquement pour les bases SQLite sur fichier.',
    ar: 'التنزيل والرفع متاحان فقط لقواعد بيانات SQLite المخزنة كملف.'
  },
  'Choose a SQLite file first.': {fr: 'Choisissez d’abord un fichier SQLite.', ar: 'اختر ملف SQLite أولًا.'},
  'Only .sqlite, .db, or .sqlite3 files are accepted.': {
    fr: 'Seuls les fichiers .sqlite, .db ou .sqlite3 sont acceptés.',
    ar: 'يُسمح فقط بملفات .sqlite أو .db أو .sqlite3.'
  },
  'Loading database information…': {
    fr: 'Chargement des informations de la base…',
    ar: 'جارٍ تحميل معلومات قاعدة البيانات…'
  },
  'The uploaded file is validated (SQLite header, integrity check, and required tables) before replacing the active database.': {
    fr: 'Le fichier importé est vérifié (en-tête SQLite, intégrité et tables requises) avant de remplacer la base active.',
    ar: 'يتم التحقق من الملف المرفوع (ترويسة SQLite، فحص السلامة، والجداول المطلوبة) قبل استبدال القاعدة النشطة.'
  },
  'All labs': {fr: 'Tous les labs', ar: 'كل المختبرات'},
  'Refresh': {fr: 'Actualiser', ar: 'تحديث'},
  'Refreshing…': {fr: 'Actualisation…', ar: 'جارٍ التحديث…'},
  'Auto-refresh every 30s': {fr: 'Actualisation auto toutes les 30 s', ar: 'تحديث تلقائي كل 30 ثانية'},
  'Last updated:': {fr: 'Dernière mise à jour :', ar: 'آخر تحديث:'},
  'Reset filters': {fr: 'Réinitialiser', ar: 'إعادة ضبط الفلاتر'},
  'Ordered from best score to lowest': {
    fr: 'Classés du meilleur score au plus bas',
    ar: 'مرتبة من الأعلى إلى الأدنى'
  },
  'Rank': {fr: 'Rang', ar: 'الترتيب'},
  'Time': {fr: 'Temps', ar: 'الوقت'},
  'No results match these filters.': {
    fr: 'Aucun résultat ne correspond à ces filtres.',
    ar: 'لا توجد نتائج تطابق عوامل التصفية.'
  },
  'Showing results:': {fr: 'Résultats affichés :', ar: 'النتائج المعروضة:'},
  'Could not refresh results:': {
    fr: 'Impossible d’actualiser les résultats :',
    ar: 'تعذر تحديث النتائج:'
  },
  'Username': {fr: 'Nom d’utilisateur', ar: 'اسم المستخدم'},
  'Role': {fr: 'Rôle', ar: 'الدور'},
  'Admin': {fr: 'Admin', ar: 'مسؤول'},
  'Student': {fr: 'Étudiant', ar: 'طالب'},
  'Edit account': {fr: 'Modifier le compte', ar: 'تعديل الحساب'},
  'Save account': {fr: 'Enregistrer le compte', ar: 'حفظ الحساب'},
  'Account updated.': {fr: 'Compte mis à jour.', ar: 'تم تحديث الحساب.'},
  'Profile updated.': {fr: 'Profil mis à jour.', ar: 'تم تحديث الملف الشخصي.'},
  'Suspended': {fr: 'Suspendu', ar: 'موقوف'},
  'Set password': {fr: 'Mot de passe', ar: 'تعيين كلمة المرور'},
  'No accounts match your search.': {
    fr: 'Aucun compte ne correspond à votre recherche.',
    ar: 'لا توجد حسابات تطابق بحثك.'
  },
  'Update usernames, names, emails, and progress for student and administrator accounts.': {
    fr: 'Modifiez les noms d’utilisateur, noms, e-mails et suivez les progrès des comptes étudiants et administrateurs.',
    ar: 'عدّل أسماء المستخدمين والأسماء والبريد الإلكتروني وتابع تقدّم حسابات الطلاب والمسؤولين.'
  },
  'If you change the username, the student must sign in with the new username next time.': {
    fr: 'Si vous modifiez le nom d’utilisateur, l’étudiant devra se connecter avec le nouveau nom la prochaine fois.',
    ar: 'إذا غيّرت اسم المستخدم، يجب على الطالب تسجيل الدخول بالاسم الجديد في المرة القادمة.'
  },
  'Administrator sign-in username is managed in server configuration.': {
    fr: 'Le nom d’utilisateur administrateur est géré dans la configuration du serveur.',
    ar: 'اسم مستخدم المسؤول يُدار من إعدادات الخادم.'
  },
  'Your session will stay active after changing your username.': {
    fr: 'Votre session restera active après le changement de nom d’utilisateur.',
    ar: 'ستبقى جلستك نشطة بعد تغيير اسم المستخدم.'
  },
  'Sign out': {fr: 'Déconnexion', ar: 'تسجيل الخروج'},
  'This username is already taken.': {fr: 'Ce nom d’utilisateur est déjà utilisé.', ar: 'اسم المستخدم هذا مستخدم بالفعل.'},
  'This username is not available.': {fr: 'Ce nom d’utilisateur n’est pas disponible.', ar: 'اسم المستخدم هذا غير متاح.'},
  'Enter a valid email address.': {fr: 'Saisissez une adresse e-mail valide.', ar: 'أدخل بريدًا إلكترونيًا صالحًا.'},
  'Enter a username of 1 to 100 characters.': {
    fr: 'Saisissez un nom d’utilisateur de 1 à 100 caractères.',
    ar: 'أدخل اسم مستخدم من 1 إلى 100 حرف.'
  },
  'Enter a display name of 1 to 100 characters.': {
    fr: 'Saisissez un nom affiché de 1 à 100 caractères.',
    ar: 'أدخل اسمًا معروضًا من 1 إلى 100 حرف.'
  },
  'Search by name, username, or email…': {
    fr: 'Rechercher par nom, identifiant ou e-mail…',
    ar: 'ابحث بالاسم أو اسم المستخدم أو البريد…'
  }
});

const resultMotionStyle = document.createElement('style');
resultMotionStyle.textContent = `
  .quiz-results-modal{width:min(900px,100%);max-height:92vh;overflow:auto;position:relative;padding:0!important;background:#f8f9fc!important}
  .quiz-results{position:relative;overflow:hidden;padding:26px;background:radial-gradient(ellipse at 50% -20%,#fff 5%,#f5f7ff 75%);border-radius:14px}
  .quiz-results-head{text-align:center;position:relative;z-index:1;animation:result-rise .55s cubic-bezier(.2,.8,.2,1) both}
  .quiz-results-head h2{font-size:25px;margin:4px 0 0;letter-spacing:-.04em}
  .quiz-results-sub{color:var(--muted);font-size:13px;margin:5px 0 15px}
  .results-confetti{position:absolute;inset:0 0 auto;height:210px;overflow:hidden;pointer-events:none}
  .results-confetti i{position:absolute;left:var(--x);top:-16px;width:7px;height:12px;border-radius:3px;background:var(--c);opacity:0;animation:result-confetti 1.55s ease-out var(--delay) both}
  .results-confetti i:nth-child(3n){width:6px;height:6px;border-radius:50%}
  .results-scoreline{display:flex;align-items:center;justify-content:center;gap:20px;flex-wrap:wrap;margin:12px 0 20px;animation:result-rise .65s .08s both}
  .results-score-ring{--score:0%;width:116px;height:116px;border-radius:50%;display:grid;place-content:center;text-align:center;background:radial-gradient(closest-side,#fff 82%,transparent 84%),conic-gradient(#315ee8 var(--score),#e6eaf2 0);box-shadow:0 10px 28px #315ee822}
  .results-score-ring strong{font-size:27px;line-height:1.15}.results-score-ring small{font-size:11px;color:var(--muted)}
  .results-rank-card{min-width:190px;text-align:left;padding:12px 16px;border:1px solid #e7eaf1;border-radius:13px;background:#ffffffd9;box-shadow:0 8px 22px #17212b0a}
  .results-rank-card b{display:block;font-size:20px}.results-rank-card small{color:var(--muted)}
  .results-medal{display:inline-grid;place-items:center;width:35px;height:35px;margin-right:8px;vertical-align:middle;border-radius:50%;font-size:18px;box-shadow:inset 0 2px 4px #ffffff9c,0 3px 8px #17212b20}
  .results-medal.gold{background:linear-gradient(145deg,#fff2ae,#dfa82e 65%,#f8d978);color:#845700}
  .results-medal.silver{background:linear-gradient(145deg,#fff,#aab6c4 65%,#e1e6ec);color:#4d5c6c}
  .results-medal.bronze{background:linear-gradient(145deg,#ffe1c7,#b56b3d 65%,#e6a178);color:#713b1e}
  .results-medal.other{background:#e9edff;color:#315ee8}
  .results-visual-grid{display:grid;grid-template-columns:1fr 1fr;gap:13px;margin:18px 0}
  .results-chart,.results-podium{padding:16px;border:1px solid #e6eaf0;border-radius:13px;background:white;box-shadow:0 5px 18px #17212b08}
  .results-podium{grid-column:1/-1}
  .results-chart h3,.results-podium h3{font-size:13px;margin:0 0 12px}
  .result-bar-row{display:grid;grid-template-columns:minmax(66px,1fr) minmax(90px,2fr) auto;gap:8px;align-items:center;margin:10px 0;font-size:11px}
  .result-bar-name{overflow:hidden;text-overflow:ellipsis;white-space:nowrap;color:#526071}
  .result-bar-track{height:9px;background:#edf0f5;border-radius:9px;overflow:hidden}
  .result-bar-fill{height:100%;width:var(--w);transform-origin:left;background:linear-gradient(90deg,#6685ff,#315ee8);border-radius:9px;animation:result-bar-grow .8s cubic-bezier(.2,.8,.2,1) both;animation-delay:var(--delay)}
  .result-bar-fill.time{background:linear-gradient(90deg,#27a782,#168465)}
  .result-bar-value{font-variant-numeric:tabular-nums;font-weight:700;color:#344052;white-space:nowrap}
  .results-podium-items{display:grid;grid-template-columns:repeat(3,1fr);gap:8px;align-items:end;min-height:140px}
  .results-podium-place{text-align:center;min-width:0;animation:result-rise .5s both;animation-delay:var(--delay)}
  .results-podium-place strong{display:block;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;font-size:11px;margin:5px 0 7px}
  .results-podium-step{display:grid;place-items:center;border-radius:9px 9px 3px 3px;color:#fff;font-size:16px;font-weight:800;box-shadow:inset 0 1px 0 #ffffff75}
  .results-podium-place.first .results-podium-step{height:68px;background:linear-gradient(155deg,#f5ce59,#ba8110)}
  .results-podium-place.second .results-podium-step{height:49px;background:linear-gradient(155deg,#ccd5df,#78889b)}
  .results-podium-place.third .results-podium-step{height:38px;background:linear-gradient(155deg,#e6a77d,#95532f)}
  .results-podium-place .results-medal{width:30px;height:30px;margin:0;font-size:16px}
  .results-standings{margin:14px 0;border:1px solid #e6eaf0;border-radius:12px;background:white;overflow:hidden}
  .results-standings summary{cursor:pointer;padding:12px 15px;font-weight:700;font-size:13px}
  .results-feedback{padding:0 14px 12px;max-height:230px;overflow:auto}
  .results-feedback .quiz-question{padding:10px 0}
  .results-answer-review{border-color:#dce5f5;background:linear-gradient(145deg,#fff,#f6f8fd)}
  .results-answer-review summary{display:flex;align-items:center;justify-content:space-between;gap:12px;padding:15px 17px;color:#1d2b43}
  .answer-review-summary-title{display:flex;align-items:center;gap:11px}
  .answer-review-summary-icon{display:grid;place-items:center;width:34px;height:34px;border-radius:10px;background:#e8efff;color:#315ee8;font-size:16px}
  .answer-review-summary-copy{display:grid;gap:2px}
  .answer-review-summary-copy small{color:#718096;font-size:11px;font-weight:500}
  .answer-review-count{padding:5px 9px;border-radius:99px;background:#edf1f7;color:#526071;font-size:11px;font-weight:700;white-space:nowrap}
  .results-answer-review[open] summary{border-bottom:1px solid #e6eaf0}
  .answer-review-list{display:grid;gap:10px;padding:13px}
  .answer-review-item{padding:14px 15px;border:1px solid;border-inline-start-width:4px;border-radius:11px;animation:result-rise .4s both;animation-delay:var(--delay)}
  .answer-review-item.answer-correct{border-color:#cce9dc;border-inline-start-color:#168465;background:linear-gradient(110deg,#f0faf5,#fff 72%)}
  .answer-review-item.answer-incorrect{border-color:#f0d6d2;border-inline-start-color:#c45151;background:linear-gradient(110deg,#fff4f1,#fff 72%)}
  .answer-review-head{display:flex;align-items:flex-start;gap:10px}
  .answer-review-icon{display:grid;place-items:center;flex:0 0 25px;height:25px;margin-top:1px;border-radius:50%;font-size:13px;font-weight:800}
  .answer-correct .answer-review-icon{background:#d8f1e5;color:#11714f}
  .answer-incorrect .answer-review-icon{background:#fde2dc;color:#a43d37}
  .answer-review-prompt{flex:1;color:#243247;font-size:13px;font-weight:700;line-height:1.45}
  .answer-review-status{padding:4px 8px;border-radius:99px;font-size:10px;font-weight:750;white-space:nowrap}
  .answer-correct .answer-review-status{background:#dff3e9;color:#13744f}
  .answer-incorrect .answer-review-status{background:#fde5df;color:#a43d37}
  .answer-review-explanation{margin:8px 0 0 35px;color:#596779;font-size:12px;line-height:1.55}
  .answer-review-correct-answer{display:flex;align-items:baseline;gap:7px;flex-wrap:wrap;margin:10px 0 0 35px;padding:8px 10px;border:1px solid #d8e8fb;border-radius:8px;background:#eef6ff;color:#31527f;font-size:12px}
  .answer-review-correct-answer small{color:#617b9a;font-size:10px;font-weight:700;text-transform:uppercase;letter-spacing:.04em}
  .answer-review-correct-answer strong{color:#203c66}
  html[dir=rtl] .answer-review-explanation,html[dir=rtl] .answer-review-correct-answer{margin-left:0;margin-right:35px}
  @media(max-width:540px){.results-answer-review summary{align-items:flex-start}.answer-review-status{margin-left:auto}.answer-review-item{padding:12px 10px}.answer-review-explanation,.answer-review-correct-answer{margin-left:0}.answer-review-head{flex-wrap:wrap}}
  .results-actions{display:flex;justify-content:center;gap:8px;flex-wrap:wrap;padding-top:6px}
  @keyframes result-rise{from{opacity:0;transform:translateY(14px) scale(.98)}to{opacity:1;transform:translateY(0) scale(1)}}
  @keyframes result-bar-grow{from{transform:scaleX(.05)}to{transform:scaleX(1)}}
  @keyframes result-confetti{0%{opacity:0;transform:translateY(-10px) rotate(0)}12%{opacity:1}100%{opacity:0;transform:translateY(220px) rotate(430deg)}}
  @media(max-width:640px){.quiz-results{padding:19px 14px}.results-visual-grid{grid-template-columns:1fr}.results-rank-card{min-width:160px}.quiz-results-head h2{font-size:21px}}
  @media(prefers-reduced-motion:reduce){.quiz-results-modal *{animation:none!important;scroll-behavior:auto!important}}
  .db-meta{display:grid;grid-template-columns:repeat(auto-fit,minmax(170px,1fr));gap:10px;margin:0 0 14px}
  .db-meta-item{padding:11px 13px;border:1px solid var(--line);border-radius:10px;background:#f8f9fc}
  .db-meta-item small{display:block;color:var(--muted);font-size:11px;margin-bottom:2px}
  .db-meta-item b{font-size:13px;word-break:break-all}
  .db-status{margin-bottom:16px;padding:12px 15px;border-radius:10px;border:1px solid var(--line);font-size:13px}
  .db-status.ok{background:#edf9f4;border-color:#bfe8d6;color:#11644a}
  .db-status.err{background:#fff3f1;border-color:#f0ccc6;color:#9f3834}
  .db-actions-row{display:flex;gap:10px;flex-wrap:wrap;align-items:center}
  .db-path{display:block;color:var(--muted);font-size:12px;word-break:break-all;margin:0 0 14px}
  .results-toolbar{display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap;margin-bottom:15px}
  .results-toolbar .filters{margin-bottom:0;align-items:center}
  .results-live-meta{display:flex;align-items:center;gap:10px;flex-wrap:wrap;font-size:12px;color:var(--muted)}
  .results-live-dot{display:inline-block;width:8px;height:8px;border-radius:50%;background:var(--green);flex:0 0 8px}
  .results-live-dot.loading{background:var(--blue);animation:results-pulse 1s ease-in-out infinite}
  .results-live-dot.error{background:var(--red)}
  .results-rank-badge{display:inline-grid;place-items:center;min-width:26px;height:26px;padding:0 6px;border-radius:99px;font-size:12px;font-weight:750;background:#f0f3f7;color:#4a5564;font-variant-numeric:tabular-nums}
  .results-rank-badge.gold{background:linear-gradient(145deg,#fff2ae,#dfa82e 70%,#f8d978);color:#6e4700}
  .results-rank-badge.silver{background:linear-gradient(145deg,#fff,#aab6c4 70%,#e1e6ec);color:#3c4a59}
  .results-rank-badge.bronze{background:linear-gradient(145deg,#ffe1c7,#b56b3d 70%,#e6a178);color:#5c2f17}
  @keyframes results-pulse{0%,100%{opacity:1}50%{opacity:.35}}
`;
document.head.appendChild(resultMotionStyle);

window.navItems = function () {
  const items = baseNavItems();
  if (user?.role === 'ADMIN') {
    items.push(['simulation', '♙', tr('Student simulation')]);
    items.push(['database', '⛁', 'Database']);
  }
  return items;
};
window.render = function () {
  baseRender();
  if (user?.role !== 'ADMIN') {
    stopResultsAutoRefresh();
    return;
  }
  if (page !== 'results') {
    stopResultsAutoRefresh();
  }
  if (page === 'results') {
    const entering = !resultsPageActive;
    resultsPageActive = true;
    if (entering) {
      resultsRows = filterAndSortCachedAttempts();
      resultsError = null;
    }
    document.querySelector('#content').innerHTML = quizResultsPage();
    bindResultsPage();
    translatePage(document.querySelector('#content'));
    if (entering) loadQuizResults();
    return;
  }
  if (page === 'students') {
    document.querySelector('#content').innerHTML = studentsManagementPage();
    bindStudentsPage();
    translatePage(document.querySelector('#content'));
    return;
  }
  if (page === 'simulation') {
    document.querySelector('#content').innerHTML = simulationPage();
    bindSimulationPage();
    const runId = localStorage.getItem(simulationRunKey);
    if (runId && !simulationResult && !loadingSimulationRun) loadSimulationRun(runId);
    return;
  }
  if (page === 'database') {
    document.querySelector('#content').innerHTML = databasePage();
    bindDatabasePage();
    translatePage(document.querySelector('#content'));
    if (!databaseInfoLoaded && !loadingDatabaseInfo) loadDatabaseInfo();
  }
};

function clearResultsRefreshTimer() {
  if (resultsRefreshTimer) {
    clearTimeout(resultsRefreshTimer);
    resultsRefreshTimer = null;
  }
}

function stopResultsAutoRefresh() {
  clearResultsRefreshTimer();
  resultsRequestToken++;
  resultsLoading = false;
  resultsPageActive = false;
}

function scheduleNextResultsRefresh() {
  clearResultsRefreshTimer();
  if (!resultsPageActive || page !== 'results' || user?.role !== 'ADMIN') return;
  resultsRefreshTimer = setTimeout(() => {
    loadQuizResults();
  }, RESULTS_REFRESH_INTERVAL_MS);
}

function sortResultsBest(rows) {
  return (rows || []).slice().sort((a, b) => {
    const ratioA = Number(a.total) > 0 ? Number(a.score) / Number(a.total) : 0;
    const ratioB = Number(b.total) > 0 ? Number(b.score) / Number(b.total) : 0;
    if (ratioB !== ratioA) return ratioB - ratioA;
    const durA = Number(a.durationMs) > 0 ? Number(a.durationMs) : Number.MAX_SAFE_INTEGER;
    const durB = Number(b.durationMs) > 0 ? Number(b.durationMs) : Number.MAX_SAFE_INTEGER;
    if (durA !== durB) return durA - durB;
    const dateA = new Date(a.completedAt || a.date || a.startedAt || 0).getTime();
    const dateB = new Date(b.completedAt || b.date || b.startedAt || 0).getTime();
    if (dateB !== dateA) return dateB - dateA;
    return (Number(b.id) || 0) - (Number(a.id) || 0);
  });
}

function filterAndSortCachedAttempts() {
  const filtered = (db.attempts || []).filter(attempt => {
    if (resultsFilters.courseId && String(attempt.courseId) !== String(resultsFilters.courseId)) return false;
    if (resultsFilters.labId && String(attempt.labId) !== String(resultsFilters.labId)) return false;
    return true;
  });
  return sortResultsBest(filtered);
}

function availableResultsLabs() {
  const labs = Array.isArray(db.labs) && db.labs.length
    ? db.labs
    : [];
  if (labs.length) {
    return resultsFilters.courseId
      ? labs.filter(lab => String(lab.courseId) === String(resultsFilters.courseId))
      : labs;
  }
  const byId = new Map();
  (db.attempts || []).concat(resultsRows || []).forEach(attempt => {
    if (attempt.labId == null) return;
    if (resultsFilters.courseId && String(attempt.courseId) !== String(resultsFilters.courseId)) return;
    if (!byId.has(Number(attempt.labId))) {
      byId.set(Number(attempt.labId), {
        id: attempt.labId,
        courseId: attempt.courseId,
        labNo: attempt.partNo || 1,
        title: attempt.labTitle || ('Lab ' + (attempt.partNo || 1))
      });
    }
  });
  return Array.from(byId.values()).sort((a, b) => Number(a.courseId) - Number(b.courseId) || Number(a.labNo) - Number(b.labNo));
}

function formatLabOptionLabel(lab, includeCourse) {
  const title = lab.title || ('Lab ' + lab.labNo);
  const labText = /^lab\s+/i.test(title) ? title : 'Lab ' + lab.labNo + ' · ' + title;
  const course = includeCourse ? courseBy(lab.courseId) : null;
  const labelText = course ? course.title + ' — ' + labText : labText;
  return labelText + ' (#' + lab.id + ')';
}

function resultsLabOptionsHtml() {
  const includeCourse = !resultsFilters.courseId;
  const labs = availableResultsLabs();
  return '<option value="">' + esc(tr('All labs')) + '</option>' +
    labs.map(lab => '<option value="' + lab.id + '" ' +
      (String(resultsFilters.labId) === String(lab.id) ? 'selected' : '') + '>' +
      esc(formatLabOptionLabel(lab, includeCourse)) + '</option>').join('');
}

function resultsStatusInnerHtml() {
  const dotClass = resultsLoading ? 'loading' : resultsError ? 'error' : '';
  const statusText = resultsLoading
    ? tr('Refreshing…')
    : resultsError
      ? tr('Could not refresh results:') + ' ' + resultsError
      : tr('Auto-refresh every 30s');
  const updatedHtml = resultsLastUpdated
    ? '<span>' + esc(tr('Last updated:')) + ' ' + esc(resultsLastUpdated.toLocaleTimeString()) + '</span>'
    : '';
  return '<span class="results-live-dot ' + dotClass + '" aria-hidden="true"></span>' +
    '<span>' + esc(statusText) + '</span>' +
    updatedHtml;
}

function resultsTableInnerHtml(rows) {
  const body = rows.length
    ? rows.map((attempt, index) => {
      const rank = index + 1;
      const rankClass = rank === 1 ? 'gold' : rank === 2 ? 'silver' : rank === 3 ? 'bronze' : '';
      const pct = Number(attempt.total) > 0 ? Math.round((Number(attempt.score) / Number(attempt.total)) * 100) : 0;
      const labLabel = attempt.labTitle
        ? (/^lab\s+/i.test(attempt.labTitle) ? attempt.labTitle : 'Lab ' + (attempt.partNo || 1) + ' · ' + attempt.labTitle)
        : 'Lab ' + (attempt.partNo || 1);
      const timeText = Number(attempt.durationMs) > 0 ? displayTime(attempt.durationMs) : '—';
      const completedDate = attempt.date || attempt.completedAt || attempt.startedAt;
      return '<tr>' +
        '<td><span class="results-rank-badge ' + rankClass + '">#' + rank + '</span></td>' +
        '<td><b>' + esc(attempt.studentName || 'Learner') + '</b></td>' +
        '<td>' + esc(attempt.courseTitle || '—') + '</td>' +
        '<td>' + esc(labLabel) + '</td>' +
        '<td>' + esc(label(attempt.difficulty)) + '</td>' +
        '<td><b>' + attempt.score + '/' + attempt.total + '</b> · ' + pct + '%</td>' +
        '<td>' + esc(timeText) + '</td>' +
        '<td>' + (completedDate ? esc(new Date(completedDate).toLocaleString()) : '—') + '</td>' +
        '</tr>';
    }).join('')
    : '<tr><td colspan="8">' + empty(tr('No results match these filters.')) + '</td></tr>';

  return '<table class="table"><thead><tr>' +
    '<th>' + esc(tr('Rank')) + '</th>' +
    '<th>' + esc(tr('Learner')) + '</th>' +
    '<th>' + esc(tr('Course')) + '</th>' +
    '<th>' + esc(tr('Lab')) + '</th>' +
    '<th>' + esc(tr('Level')) + '</th>' +
    '<th>Score</th>' +
    '<th>' + esc(tr('Time')) + '</th>' +
    '<th>' + esc(tr('Completed')) + '</th>' +
    '</tr></thead><tbody>' + body + '</tbody></table>';
}

function quizResultsPage() {
  const courseOptions = '<option value="">' + esc(tr('All courses')) + '</option>' +
    db.courses.map(course => '<option value="' + course.id + '" ' +
      (String(resultsFilters.courseId) === String(course.id) ? 'selected' : '') + '>' +
      esc(course.title + ' (#' + course.id + ')') + '</option>').join('');
  const hasFilters = Boolean(resultsFilters.courseId || resultsFilters.labId);
  return '<div class="heading"><div><div class="eyebrow">Insights</div><h1>' + esc(tr('Quiz results')) + '</h1>' +
    '<p>' + esc(tr('Completed assessments and learner scores.')) + ' · ' + esc(tr('Ordered from best score to lowest')) + '</p></div>' +
    '<button type="button" class="btn" id="refreshResultsBtn" ' + (resultsLoading ? 'disabled' : '') + '>' +
    esc(tr(resultsLoading ? 'Refreshing…' : 'Refresh')) + '</button></div>' +
    '<div class="results-toolbar"><div class="filters">' +
    '<select class="select" id="resultsCourseFilter" aria-label="Course">' + courseOptions + '</select>' +
    '<select class="select" id="resultsLabFilter" aria-label="Lab">' + resultsLabOptionsHtml() + '</select>' +
    '<button type="button" class="btn" id="resetResultsFilters" ' + (hasFilters ? '' : 'disabled') + '>' + esc(tr('Reset filters')) + '</button>' +
    '</div><div class="results-live-meta" id="resultsStatus" role="status" aria-live="polite">' + resultsStatusInnerHtml() + '</div></div>' +
    '<div class="panel"><div class="panel-head"><div><p id="resultsCount">' + esc(tr('Showing results:')) + ' ' + resultsRows.length + '</p></div></div>' +
    '<div class="table-wrap" id="resultsTableContainer">' + resultsTableInnerHtml(resultsRows) + '</div></div>';
}

function updateResultsDom() {
  if (!resultsPageActive || page !== 'results') return;
  const statusEl = document.querySelector('#resultsStatus');
  if (statusEl) statusEl.innerHTML = resultsStatusInnerHtml();
  const tableEl = document.querySelector('#resultsTableContainer');
  if (tableEl) tableEl.innerHTML = resultsTableInnerHtml(resultsRows);
  const countEl = document.querySelector('#resultsCount');
  if (countEl) countEl.textContent = tr('Showing results:') + ' ' + resultsRows.length;
  const refreshBtn = document.querySelector('#refreshResultsBtn');
  if (refreshBtn) {
    refreshBtn.disabled = resultsLoading;
    refreshBtn.textContent = tr(resultsLoading ? 'Refreshing…' : 'Refresh');
  }
  const resetBtn = document.querySelector('#resetResultsFilters');
  if (resetBtn) resetBtn.disabled = !(resultsFilters.courseId || resultsFilters.labId);
}

function bindResultsPage() {
  document.querySelector('#resultsCourseFilter')?.addEventListener('change', event => {
    resultsFilters.courseId = event.target.value;
    if (resultsFilters.labId) {
      const stillValid = availableResultsLabs().some(lab => String(lab.id) === String(resultsFilters.labId));
      if (!stillValid) resultsFilters.labId = '';
    }
    const labSelect = document.querySelector('#resultsLabFilter');
    if (labSelect) labSelect.innerHTML = resultsLabOptionsHtml();
    loadQuizResults();
  });
  document.querySelector('#resultsLabFilter')?.addEventListener('change', event => {
    resultsFilters.labId = event.target.value;
    loadQuizResults();
  });
  document.querySelector('#resetResultsFilters')?.addEventListener('click', () => {
    resultsFilters.courseId = '';
    resultsFilters.labId = '';
    const courseSelect = document.querySelector('#resultsCourseFilter');
    if (courseSelect) courseSelect.value = '';
    const labSelect = document.querySelector('#resultsLabFilter');
    if (labSelect) labSelect.innerHTML = resultsLabOptionsHtml();
    loadQuizResults();
  });
  document.querySelector('#refreshResultsBtn')?.addEventListener('click', () => {
    if (!resultsLoading) loadQuizResults();
  });
}

async function loadQuizResults() {
  clearResultsRefreshTimer();
  if (!resultsPageActive || page !== 'results' || user?.role !== 'ADMIN') return;
  const requestToken = ++resultsRequestToken;
  resultsLoading = true;
  updateResultsDom();
  let stopPolling = false;
  try {
    const params = new URLSearchParams({sort: 'best'});
    if (resultsFilters.courseId) params.set('courseId', resultsFilters.courseId);
    if (resultsFilters.labId) params.set('labId', resultsFilters.labId);
    const data = await api('/attempts?' + params.toString());
    if (requestToken !== resultsRequestToken || !resultsPageActive || page !== 'results' || user?.role !== 'ADMIN') return;
    resultsRows = (Array.isArray(data) ? data : []).map(attempt => ({
      ...attempt,
      date: attempt.completedAt || attempt.startedAt,
      studentId: attempt.studentId ?? user.id
    }));
    resultsError = null;
    resultsLastUpdated = new Date();
  } catch (error) {
    if (requestToken !== resultsRequestToken || !resultsPageActive || page !== 'results' || user?.role !== 'ADMIN') return;
    resultsError = error.message;
    if (error.status === 401) stopPolling = true;
  } finally {
    if (requestToken === resultsRequestToken) {
      resultsLoading = false;
      updateResultsDom();
      if (!stopPolling) scheduleNextResultsRefresh();
    }
  }
}

function formatFileSize(bytes) {
  const size = Number(bytes) || 0;
  if (size < 1024) return size + ' B';
  if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB';
  return (size / (1024 * 1024)).toFixed(2) + ' MB';
}

function databasePage() {
  const info = databaseInfo;
  const fileBased = info ? Boolean(info.fileBased) : true;
  const statusHtml = databaseStatus
    ? '<div class="db-status ' + (databaseStatus.type === 'error' ? 'err' : 'ok') + '" role="' +
      (databaseStatus.type === 'error' ? 'alert' : 'status') + '">' + esc(databaseStatus.message) + '</div>'
    : '';
  const metricsHtml = info
    ? '<div class="metrics">' +
      '<div class="metric"><div class="metric-head"><span>Courses</span><span class="metric-icon">▤</span></div><strong>' + (info.courses ?? 0) + '</strong></div>' +
      '<div class="metric"><div class="metric-head"><span>Questions</span><span class="metric-icon">☷</span></div><strong>' + (info.questions ?? 0) + '</strong></div>' +
      '<div class="metric"><div class="metric-head"><span>Students</span><span class="metric-icon">♙</span></div><strong>' + (info.students ?? 0) + '</strong></div>' +
      '<div class="metric"><div class="metric-head"><span>Quizzes completed</span><span class="metric-icon">✓</span></div><strong>' + (info.attempts ?? 0) + '</strong></div>' +
      '</div>'
    : '';
  const metaHtml = info
    ? '<div class="db-meta">' +
      '<div class="db-meta-item"><small>File name</small><b>' + esc(info.fileName || '—') + '</b></div>' +
      '<div class="db-meta-item"><small>File size</small><b>' + (fileBased ? esc(formatFileSize(info.sizeBytes)) : '—') + '</b></div>' +
      '<div class="db-meta-item"><small>Last modified</small><b>' + (info.lastModified ? esc(new Date(info.lastModified).toLocaleString()) : '—') + '</b></div>' +
      '</div>' + (info.filePath ? '<code class="db-path">' + esc(info.filePath) + '</code>' : '')
    : '<p class="hint">Loading database information…</p>';
  const unavailableHtml = info && !fileBased
    ? '<p class="hint">Download and upload are only available for file-based SQLite databases.</p>'
    : '';

  return '<div class="heading"><div><div class="eyebrow">Storage</div><h1>Database management</h1>' +
    '<p>Download a consistent SQLite backup or upload a replacement database file.</p></div>' +
    '<button type="button" class="btn" id="refreshDatabaseInfo">Refresh info</button></div>' +
    statusHtml + metricsHtml +
    '<section class="panel" style="margin-bottom:16px"><div class="panel-head"><div><h2>Active database</h2></div></div>' + metaHtml + unavailableHtml + '</section>' +
    '<div class="layout">' +
    '<section class="panel"><div class="panel-head"><div><h2>Backup &amp; download</h2>' +
    '<p>Export a clean snapshot of the active SQLite database directly to your browser.</p></div></div>' +
    '<div class="db-actions-row"><button type="button" class="btn primary" id="downloadDatabaseBtn" ' + (fileBased ? '' : 'disabled') + '>Download SQLite file</button></div></section>' +
    '<section class="panel"><div class="panel-head"><div><h2>Upload &amp; replace</h2>' +
    '<p>A safety backup of the current database is created automatically before replacement.</p></div></div>' +
    '<form id="uploadDatabaseForm" class="modal-form">' +
    '<div class="field"><label for="databaseFileInput">Select a SQLite file (.sqlite, .db, .sqlite3)</label>' +
    '<input type="file" id="databaseFileInput" name="file" accept=".sqlite,.db,.sqlite3" ' + (fileBased ? 'required' : 'disabled') + '></div>' +
    '<p class="hint">The uploaded file is validated (SQLite header, integrity check, and required tables) before replacing the active database.</p>' +
    '<div class="db-actions-row"><button type="submit" class="btn danger" id="uploadDatabaseBtn" ' + (fileBased ? '' : 'disabled') + '>Upload and replace database</button></div>' +
    '</form></section></div>';
}

function bindDatabasePage() {
  document.querySelector('#refreshDatabaseInfo')?.addEventListener('click', () => {
    databaseStatus = null;
    databaseInfoLoaded = false;
    loadDatabaseInfo();
  });
  document.querySelector('#downloadDatabaseBtn')?.addEventListener('click', downloadDatabaseFile);
  document.querySelector('#uploadDatabaseForm')?.addEventListener('submit', uploadDatabaseFile);
}

async function loadDatabaseInfo() {
  loadingDatabaseInfo = true;
  databaseInfoLoaded = true;
  try {
    databaseInfo = await api('/database/info');
  } catch (error) {
    databaseStatus = {type: 'error', message: error.message};
  } finally {
    loadingDatabaseInfo = false;
    if (page === 'database') render();
  }
}

function parseDownloadFilename(contentDisposition, fallback) {
  if (!contentDisposition) return fallback;
  const utf8Match = contentDisposition.match(/filename\*\s*=\s*UTF-8''([^;]+)/i);
  if (utf8Match?.[1]) {
    try { return decodeURIComponent(utf8Match[1].trim()); } catch {}
  }
  const plainMatch = contentDisposition.match(/filename\s*=\s*"?([^";]+)"?/i);
  return plainMatch?.[1]?.trim() || fallback;
}

async function downloadDatabaseFile() {
  const button = document.querySelector('#downloadDatabaseBtn');
  if (!button) return;
  const previousLabel = button.textContent;
  button.disabled = true;
  button.textContent = tr('Preparing download…');
  try {
    const headers = {};
    if (token()) headers.Authorization = 'Bearer ' + token();
    const response = await fetch('/api/quiz/database/download', {headers});
    if (!response.ok) {
      let message = 'Request failed (' + response.status + ')';
      try { message = (await response.json()).detail || message; } catch {}
      throw new Error(message);
    }
    const fileName = parseDownloadFilename(response.headers.get('Content-Disposition'), databaseInfo?.fileName || 'quiz-database.sqlite');
    const blob = await response.blob();
    const objectUrl = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = objectUrl;
    link.download = fileName;
    document.body.appendChild(link);
    link.click();
    link.remove();
    setTimeout(() => URL.revokeObjectURL(objectUrl), 1000);
    databaseStatus = {type: 'ok', message: tr('Database downloaded.') + ' (' + fileName + ')'};
    notify('Database downloaded.');
  } catch (error) {
    databaseStatus = {type: 'error', message: error.message};
    notify(error.message);
  } finally {
    button.disabled = false;
    button.textContent = previousLabel;
    if (page === 'database') render();
  }
}

async function uploadDatabaseFile(event) {
  event.preventDefault();
  const input = document.querySelector('#databaseFileInput');
  const file = input?.files?.[0];
  if (!file) {
    notify('Choose a SQLite file first.');
    return;
  }
  const lowerName = file.name.toLowerCase();
  if (!lowerName.endsWith('.sqlite') && !lowerName.endsWith('.db') && !lowerName.endsWith('.sqlite3')) {
    const message = tr('Only .sqlite, .db, or .sqlite3 files are accepted.');
    databaseStatus = {type: 'error', message};
    notify(message);
    render();
    return;
  }
  if (!confirm(tr('Replace the active SQLite database? A backup of the current database will be saved first.'))) return;

  const button = document.querySelector('#uploadDatabaseBtn');
  if (button) {
    button.disabled = true;
    button.textContent = tr('Uploading…');
  }
  try {
    const formData = new FormData();
    formData.append('file', file);
    const headers = {};
    if (token()) headers.Authorization = 'Bearer ' + token();
    const response = await fetch('/api/quiz/database/upload', {method: 'POST', headers, body: formData});
    const payload = await response.json().catch(() => ({}));
    if (!response.ok) {
      throw new Error(payload.detail || 'Request failed (' + response.status + ')');
    }
    databaseInfo = payload.info || null;
    databaseInfoLoaded = Boolean(payload.info);
    simulationResult = null;
    localStorage.removeItem(simulationRunKey);
    const backupNote = payload.backupFile ? ' ' + tr('Backup saved:') + ' ' + payload.backupFile : '';
    databaseStatus = {type: 'ok', message: tr('Database replaced successfully.') + backupNote};
    try { await window.refreshData(); } catch (refreshError) { notify(refreshError.message); }
    notify('Database replaced successfully.');
  } catch (error) {
    databaseStatus = {type: 'error', message: error.message};
    notify(error.message);
  } finally {
    if (page === 'database') render();
  }
}

function simulationPage() {
  const courses = db.courses.filter(course => Number(course.published) === 1);
  const selectedCourseId = Number(courses[0]?.id || 0);
  return '<div class="heading"><div><div class="eyebrow">Testing</div><h1>' + tr('Student simulation') + '</h1><p>' + tr('The simulation creates ten student accounts and completed quiz attempts in the database.') + '</p></div></div>' +
    '<div class="layout"><section class="panel"><div class="panel-head"><div><h2>Run a student simulation</h2><p>Choose a published course, active lab, and difficulty.</p></div></div>' +
    '<form class="modal-form" id="simulationForm"><div class="field"><label>Course</label><select name="courseId" id="simulationCourse" required>' +
    courses.map(course => '<option value="' + course.id + '">' + esc(course.title) + '</option>').join('') +
    '</select></div><div class="field"><label>Active lab</label><select name="labNo" id="simulationLab" required>' + simulationLabOptions(selectedCourseId) +
    '</select></div><div class="field"><label>Difficulty</label><select name="difficulty"><option>BEGINNER</option><option>INTERMEDIATE</option><option>ADVANCED</option></select></div>' +
    '<button class="btn primary" id="runSimulation" type="submit">' + tr('Generate 10 students') + '</button></form></section>' +
    '<section class="panel"><div class="panel-head"><div><h2>After testing</h2><p>' + tr('Reset removes only the accounts, attempts, and answers created by this simulation run.') + '</p></div></div>' +
    '<button class="btn danger" id="resetSimulation" type="button" ' + (simulationResult ? '' : 'disabled') + '>' + tr('Reset simulated student data') + '</button></section></div>' +
    '<div id="simulationResults" style="margin-top:18px">' + (simulationResult ? simulationResultsHtml() : '<section class="panel empty">Run the simulation to see ten real database results and their ranking.</section>') + '</div>';
}

function simulationLabOptions(courseId) {
  const labs = (db.labs || []).filter(lab => Number(lab.courseId) === Number(courseId) && Number(lab.activated) === 1);
  return labs.map(lab => '<option value="' + lab.labNo + '">' + esc(lab.title) + ' · ' + lab.questionCount + ' questions</option>').join('') || '<option value="">No active labs</option>';
}

function simulationResultsHtml() {
  if (!simulationResult) return '';
  const standings = simulationResult.standings || [];
  const rows = (simulationResult.standings || []).map(entry => '<tr><td><b>' + entry.rank + '</b> ' + (entry.medal ? esc(tr(entry.medal[0] + entry.medal.slice(1).toLowerCase())) : '—') +
    '</td><td>' + esc(entry.displayName) + '<small>' + esc(entry.login) + '</small></td><td>' + entry.score + '/' + entry.total + ' · ' + Math.round(100 * entry.score / entry.total) + '%</td><td>' + displayTime(entry.durationMs) + '</td></tr>').join('');
  return '<section class="panel"><div class="panel-head"><div><h2>' + tr('Simulation standings') + '</h2><p>' + esc(simulationResult.courseTitle) + ' · Lab ' + simulationResult.labNo + ' · ' + esc(simulationResult.difficulty) + '</p></div></div>' +
    '<p class="hint">All ten accounts use the test password <b>' + esc(simulationResult.simulationPassword) + '</b>. Top three receive medals; equal marks are ordered by time.</p>' +
    resultVisualsHtml(standings) +
    '<div class="table-wrap"><table class="table"><thead><tr><th>Place</th><th>Test student / username</th><th>Mark</th><th>Time</th></tr></thead><tbody>' + rows + '</tbody></table></div></section>';
}

function bindSimulationPage() {
  const courseSelect = document.querySelector('#simulationCourse');
  courseSelect?.addEventListener('change', event => {
    document.querySelector('#simulationLab').innerHTML = simulationLabOptions(event.target.value);
  });
  document.querySelector('#simulationForm')?.addEventListener('submit', runStudentSimulation);
  document.querySelector('#resetSimulation')?.addEventListener('click', resetStudentSimulation);
}

async function loadSimulationRun(runId) {
  loadingSimulationRun = true;
  try {
    simulationResult = await api('/simulation/' + encodeURIComponent(runId));
    if (page === 'simulation') render();
  } catch (error) {
    if (error.status === 404) {
      localStorage.removeItem(simulationRunKey);
      simulationResult = null;
    } else notify(error.message);
  } finally {
    loadingSimulationRun = false;
  }
}

async function runStudentSimulation(event) {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  const button = document.querySelector('#runSimulation');
  button.disabled = true;
  try {
    if (simulationResult?.runId) {
      if (!confirm('Replace the current simulation run? Its ten test accounts and results will be removed.')) return;
      await api('/simulation/' + encodeURIComponent(simulationResult.runId), {method: 'DELETE'});
      localStorage.removeItem(simulationRunKey);
      simulationResult = null;
    }
    simulationResult = await api('/simulation', {
      method: 'POST',
      body: JSON.stringify({
        courseId: Number(form.get('courseId')),
        labNo: Number(form.get('labNo')),
        difficulty: form.get('difficulty')
      })
    });
    localStorage.setItem(simulationRunKey, simulationResult.runId);
    await window.refreshData();
    render();
  } catch (error) {
    notify(error.message);
  } finally {
    if (document.querySelector('#runSimulation')) document.querySelector('#runSimulation').disabled = false;
  }
}

async function resetStudentSimulation() {
  if (!simulationResult?.runId || !confirm('Delete only this run’s ten test accounts, quiz attempts, and answer records?')) return;
  const button = document.querySelector('#resetSimulation');
  button.disabled = true;
  try {
    await api('/simulation/' + encodeURIComponent(simulationResult.runId), {method: 'DELETE'});
    simulationResult = null;
    localStorage.removeItem(simulationRunKey);
    await window.refreshData();
    render();
  } catch (error) {
    notify(error.message);
    button.disabled = false;
  }
}

window.refreshData = async function () {
  await baseRefreshData();
  if (user.role === 'ADMIN') {
    const groups = await Promise.all(db.courses.map(async course =>
      (await api('/courses/' + course.id + '/labs')).map(lab => ({...lab, courseId: course.id}))
    ));
    db.labs = groups.flat();
  } else {
    db.labs = [];
  }
};

window.courseCard = function (course) {
  if (user.role !== 'ADMIN') return baseCourseCard(course);
  const count = db.questions.filter(q => q.courseId === course.id && true).length;
  return '<div class="course-card"><div class="course-icon">' + esc((course.category || 'C')[0]) + '</div>' +
    '<div><h3>' + esc(course.title) + '</h3><p>' + esc(course.description) + '</p><div style="margin-top:7px">' +
    '<span class="tag">' + esc(course.category) + '</span> <span class="tag">' + count + ' questions' + '</span></div></div>' +
    '<div class="table-actions"><button class="btn" data-action="edit-course" data-id="' + course.id + '">Edit</button>' +
    '<button class="btn primary" data-action="manage-labs" data-id="' + course.id + '">Manage modules</button></div></div>';
};

window.action = async function (actionName, id) {
  if (actionName === 'edit-student') return editStudentModal(id);
  if (actionName === 'manage-labs') return manageLabs(id);
  if (actionName === 'add-question' || actionName === 'edit-question') {
    if (!db.labs?.length) {
      try {
        await window.refreshData();
      } catch (error) {
        notify(error.message);
        return;
      }
    }
    return window.questionModal(actionName === 'edit-question' ? id : undefined);
  }
  return baseAction(actionName, id);
};

function questionLabOptions(courseId, selectedLabNo) {
  const labs = db.labs.filter(lab => Number(lab.courseId) === Number(courseId));
  return labs.map(lab => '<option value="' + lab.labNo + '" ' + (Number(selectedLabNo) === Number(lab.labNo) ? 'selected' : '') + '>' +
    esc(lab.title) + (Number(lab.activated) ? '' : ' · Locked') + '</option>').join('');
}

window.questionModal = function (id) {
  const question = db.questions.find(item => item.id === id);
  const answers = question?.answers.map(answer => [answer.text, answer.correct ? 1 : 0, answer.id]) || [['', 1], ['', 0], ['', 0]];
  const courseId = question?.courseId || db.courses[0]?.id;
  modal(id ? 'Edit question' : 'Add question', '<form id="questionForm" class="modal-form">' +
    '<div class="field"><label>Course</label><select name="courseId" id="questionCourse" required>' +
    db.courses.map(course => '<option value="' + course.id + '" ' + (Number(course.id) === Number(courseId) ? 'selected' : '') + '>' + esc(course.title) + '</option>').join('') +
    '</select></div><div class="field"><label>Lab</label><select name="labNo" id="questionLab" required>' + questionLabOptions(courseId, question?.partNo || 1) +
    '</select></div><div class="field"><label>Difficulty</label><select name="difficulty">' +
    ['BEGINNER', 'INTERMEDIATE', 'ADVANCED'].map(level => '<option ' + (question?.difficulty === level ? 'selected' : '') + '>' + level + '</option>').join('') +
    '</select></div><div class="field"><label>Question</label><textarea name="prompt" maxlength="1000" required>' + esc(question?.prompt || '') +
    '</textarea></div><div class="field"><label>Answer options <span class="hint">Select the correct answer</span></label><div class="answers-editor" id="answers">' +
    answers.map(answerField).join('') + '</div><button type="button" class="btn" id="addAnswer">＋ Add answer</button></div>' +
    '<div class="field"><label>Feedback explanation</label><textarea name="explanation" maxlength="1500">' + esc(question?.explanation || '') +
    '</textarea></div><div class="modal-actions"><button type="button" class="btn" onclick="closeModal()">Cancel</button><button class="btn primary">Save question</button></div></form>');
  bindAnswers();
  document.querySelector('#questionCourse').addEventListener('change', event => {
    document.querySelector('#questionLab').innerHTML = questionLabOptions(event.target.value, 1);
  });
  document.querySelector('#addAnswer').onclick = () => {
    const rows = document.querySelectorAll('.answer-edit');
    if (rows.length < 8) {
      document.querySelector('#answers').insertAdjacentHTML('beforeend', answerField(['', 0], rows.length));
      bindAnswers();
    }
  };
  document.querySelector('#questionForm').onsubmit = async event => {
    event.preventDefault();
    const formData = new FormData(event.currentTarget);
    const answerRows = [...document.querySelectorAll('.answer-edit')].map(row => [
      row.querySelector('[type=text]').value.trim(), row.querySelector('[type=radio]').checked ? 1 : 0
    ]).filter(answer => answer[0]);
    if (answerRows.length < 2 || answerRows.filter(answer => answer[1]).length !== 1) {
      notify('Provide two answers and mark one as correct.');
      return;
    }
    const data = {
      courseId: Number(formData.get('courseId')),
      labNo: Number(formData.get('labNo')),
      difficulty: formData.get('difficulty'),
      prompt: String(formData.get('prompt')).trim(),
      explanation: String(formData.get('explanation')).trim(),
      answers: answerRows.map(answer => ({text: answer[0], correct: !!answer[1]}))
    };
    try {
      await api(id ? '/questions/' + id : '/questions', {
        method: id ? 'PUT' : 'POST', body: JSON.stringify(data)
      });
      await refreshData();
      closeModal();
      render();
    } catch (error) {
      notify(error.message);
    }
  };
};

async function manageLabs(courseId) {
  const course = courseBy(courseId);
  if (!course) return;
  let labs;
  try {
    labs = await api('/courses/' + courseId + '/labs');
  } catch (error) {
    notify(error.message);
    return;
  }
  const rows = labs.map(lab => {
    const active = Number(lab.activated) === 1;
    const fixed = Number(lab.labNo) === 1;
    return '<div class="activity-item"><div class="activity-icon">' + lab.labNo + '</div><div><b>' + esc(lab.title) + '</b>' +
      '<small>' + lab.questionCount + ' questions · ' + (active ? 'Active' : 'Locked') + '</small></div>' +
      '<button type="button" class="btn ' + (active ? '' : 'primary') + '" data-toggle-lab="' + lab.labNo + '" ' + (fixed ? 'disabled' : '') + '>' +
      (active ? 'Deactivate' : 'Activate') + '</button></div>';
  }).join('');
  modal('Manage labs · ' + esc(course.title), '<div class="activity">' + (rows || empty('No labs yet.')) + '</div>' +
    '<form id="addLabForm" class="modal-form" style="margin-top:16px"><div class="field"><label>New lab title</label><input name="title" maxlength="120" required placeholder="For example, Lab 7 · Containers"></div>' +
    '<div class="hint">New labs start locked. Add questions, then activate the lab for students.</div><div class="modal-actions"><button class="btn primary">Add lab</button></div></form>' +
    '<div class="modal-actions"><button type="button" class="btn" onclick="closeModal()">Close</button></div>');
  document.querySelectorAll('[data-toggle-lab]').forEach(button => button.onclick = async () => {
    const labNo = Number(button.dataset.toggleLab);
    const current = labs.find(lab => Number(lab.labNo) === labNo);
    try {
      await api('/courses/' + courseId + '/labs/' + labNo + '/activation', {
        method: 'PUT', body: JSON.stringify({activated: Number(current.activated) !== 1})
      });
      await refreshData();
      manageLabs(courseId);
    } catch (error) {
      notify(error.message);
    }
  });
  document.querySelector('#addLabForm').onsubmit = async event => {
    event.preventDefault();
    const title = String(new FormData(event.currentTarget).get('title')).trim();
    try {
      await api('/courses/' + courseId + '/labs', {method: 'POST', body: JSON.stringify({title})});
      await refreshData();
      manageLabs(courseId);
    } catch (error) {
      notify(error.message);
    }
  };
}

window.startQuiz = async function (courseId) {
  const course = courseBy(courseId);
  let labs;
  try {
    labs = await api('/courses/' + courseId + '/parts?difficulty=' + encodeURIComponent(user.level));
  } catch (error) {
    notify(error.message);
    return;
  }
  const rows = labs.map(lab => {
    const active = Number(lab.activated) === 1;
    const total = Number(lab.total) || 0;
    const solved = Number(lab.solved) || 0;
    const canStart = active && total > 0;
    const complete = total > 0 && solved === total;
    return '<div class="activity-item"><div class="activity-icon">' + (complete ? '✓' : lab.partNo) + '</div><div><b>' +
      esc(lab.title || ('Lab ' + lab.partNo)) + '</b><small>' + total + ' questions · ' + solved + ' mastered · ' + (active ? 'Active' : 'Locked') + '</small></div>' +
      '<button class="btn ' + (canStart ? 'primary' : '') + '" data-lab="' + lab.partNo + '" ' + (canStart ? '' : 'disabled') + '>' +
      (canStart ? 'Start / retake' : active ? 'Add questions' : 'Locked') + '</button></div>';
  }).join('');
  modal('Choose a lab · ' + esc(course.title), '<div class="activity">' + (rows || empty('No labs have been added yet.')) +
    '</div><div class="modal-actions"><button class="btn" onclick="closeModal()">Close</button></div>');
  document.querySelectorAll('[data-lab]').forEach(button => button.onclick = () => runQuiz(courseId, Number(button.dataset.lab)));
};

function displayTime(durationMs) {
  const totalSeconds = Math.max(0, Math.round((Number(durationMs) || 0) / 1000));
  const minutes = Math.floor(totalSeconds / 60);
  const seconds = totalSeconds % 60;
  return minutes ? minutes + 'm ' + String(seconds).padStart(2, '0') + 's' : seconds + 's';
}

function placeName(rank) {
  if (rank % 100 >= 11 && rank % 100 <= 13) return rank + 'th';
  return rank + ({1: 'st', 2: 'nd', 3: 'rd'}[rank % 10] || 'th');
}

function medalClass(medal) {
  return medal === 'GOLD' ? 'gold' : medal === 'SILVER' ? 'silver' : medal === 'BRONZE' ? 'bronze' : 'other';
}

function medalName(medal) {
  return medal ? tr(medal[0] + medal.slice(1).toLowerCase()) : '';
}

function resultConfettiHtml() {
  const colors = ['#e0ad36', '#315ee8', '#168465', '#bd7247', '#9b83e8', '#bdcad8'];
  return '<div class="results-confetti" aria-hidden="true">' + Array.from({length: 24}, (_, index) =>
    '<i style="--x:' + ((index * 47 + 3) % 100) + '%;--c:' + colors[index % colors.length] + ';--delay:' + ((index % 8) * 55) + 'ms"></i>'
  ).join('') + '</div>';
}

function resultVisualsHtml(entries) {
  const top = (entries || []).slice(0, 5);
  if (!top.length) return '';
  const times = top.map(entry => Number(entry.durationMs) || 0);
  const quickest = Math.min(...times), slowest = Math.max(...times);
  const scoreRows = top.map((entry, index) => {
    const percentage = Math.round(100 * entry.score / entry.total);
    return '<div class="result-bar-row"><span class="result-bar-name">' + entry.rank + '. ' + esc(entry.displayName) + '</span><div class="result-bar-track" role="img" aria-label="' + percentage + '%"><div class="result-bar-fill" style="--w:' + percentage + '%;--delay:' + (index * 90) + 'ms"></div></div><span class="result-bar-value">' + percentage + '%</span></div>';
  }).join('');
  const timeRows = top.map((entry, index) => {
    const time = Number(entry.durationMs) || 0;
    const width = slowest === quickest ? 100 : 100 - ((time - quickest) / (slowest - quickest)) * 65;
    return '<div class="result-bar-row"><span class="result-bar-name">' + entry.rank + '. ' + esc(entry.displayName) + '</span><div class="result-bar-track" role="img" aria-label="' + displayTime(time) + '"><div class="result-bar-fill time" style="--w:' + width + '%;--delay:' + (index * 90) + 'ms"></div></div><span class="result-bar-value">' + displayTime(time) + '</span></div>';
  }).join('');
  const medals = [
    {rank: 2, name: 'SILVER', position: 'second'},
    {rank: 1, name: 'GOLD', position: 'first'},
    {rank: 3, name: 'BRONZE', position: 'third'}
  ];
  const byRank = new Map((entries || []).map(entry => [Number(entry.rank), entry]));
  const podium = medals.map((medal, index) => {
    const entry = byRank.get(medal.rank);
    return '<div class="results-podium-place ' + medal.position + '" style="--delay:' + (index * 100) + 'ms">' +
      (entry ? '<span class="results-medal ' + medalClass(medal.name) + '" aria-label="' + medalName(medal.name) + '">' + medal.rank + '</span><strong>' + esc(entry.displayName) + '</strong>' : '<span class="results-medal other">' + medal.rank + '</span><strong>—</strong>') +
      '<div class="results-podium-step">' + medal.rank + '</div></div>';
  }).join('');
  return '<div class="results-visual-grid"><section class="results-chart"><h3>' + tr('Mark comparison') + ' · ' + tr('Top finishers') + '</h3>' + scoreRows + '</section>' +
    '<section class="results-chart"><h3>' + tr('Time comparison') + ' · ' + tr('Completion time') + '</h3>' + timeRows + '</section>' +
    '<section class="results-podium"><h3>' + tr('Podium') + '</h3><div class="results-podium-items">' + podium + '</div></section></div>';
}

function quizResultHtml(courseTitle, labNo, score, total, own, board, feedbackHtml, feedbackCount, courseId) {
  const percentage = Math.round(100 * score / total);
  const badge = own ? '<span class="results-medal ' + medalClass(own.medal) + '">' + (own.rank || '✓') + '</span>' : '';
  const rankText = own ? (medalName(own.medal) ? medalName(own.medal) + ' · ' : '') + placeName(own.rank) + ' ' + tr('Your place') : '—';
  const duration = own ? displayTime(own.durationMs) : '—';
  const standings = (board || []).slice(0, 5).map(entry => '<tr><td><b>' + entry.rank + '</b></td><td>' + esc(entry.displayName) + (Number(entry.studentId) === Number(user.id) ? ' <b>(you)</b>' : '') +
    '</td><td>' + entry.score + '/' + entry.total + ' · ' + Math.round(100 * entry.score / entry.total) + '%</td><td>' + displayTime(entry.durationMs) + '</td><td>' + (entry.medal ? esc(medalName(entry.medal)) : '—') + '</td></tr>').join('');
  const standingsRows = standings || '<tr><td colspan="5">No results yet.</td></tr>';
  return '<div class="quiz-results">' + resultConfettiHtml() + '<header class="quiz-results-head"><div class="eyebrow">' + esc(courseTitle) + ' · Lab ' + labNo + '</div><h2>' + tr('Your result') + '</h2><p class="quiz-results-sub">' + tr(score === total ? 'Excellent work!' : 'Every attempt helps you learn.') + '</p></header>' +
    '<div class="results-scoreline"><div class="results-score-ring" style="--score:' + percentage + '%"><strong>' + percentage + '%</strong><small>' + score + ' / ' + total + '</small></div>' +
    '<div class="results-rank-card">' + badge + '<b>' + esc(rankText) + '</b><small>' + tr('Completion time') + ': ' + duration + ' · mark ' + score + '/' + total + '</small></div></div>' +
    resultVisualsHtml(board) + '<details class="results-standings"><summary>Lab standings · Top 5</summary><div class="results-feedback"><div class="table-wrap"><table class="table"><thead><tr><th>Place</th><th>Student</th><th>Mark</th><th>Time</th><th>Medal</th></tr></thead><tbody>' +
    (standings.length ? standingsRows : '<tr><td colspan="5">No results yet.</td></tr>') + '</tbody></table></div></div></details>' +
    '<details class="results-standings results-answer-review"><summary><span class="answer-review-summary-title"><span class="answer-review-summary-icon">✓</span><span class="answer-review-summary-copy"><strong>' + tr('Answer review') + '</strong><small>' + tr('Review each question and learn from the correct answer.') + '</small></span></span><span class="answer-review-count">' + feedbackCount + ' ' + tr('questions') + '</span></summary><div class="answer-review-list">' + feedbackHtml + '</div></details>' +
    '<div class="results-actions"><button class="btn" onclick="closeModal();startQuiz(' + Number(courseId) + ')">Choose another lab</button><button class="btn primary" onclick="closeModal();page=\'history\';render()">View my progress</button></div></div>';
}

window.runQuiz = async function (courseId, labNo) {
  const course = courseBy(courseId);
  let questions, attempt;
  try {
    questions = await api('/courses/' + courseId + '/questions?difficulty=' + encodeURIComponent(user.level) + '&part=' + labNo);
    if (!questions.length) {
      closeModal();
      notify('No questions are available in this lab yet.');
      return;
    }
    attempt = await api('/courses/' + courseId + '/attempts/start', {
      method: 'POST', body: JSON.stringify({level: user.level, partNo: labNo})
    });
  } catch (error) {
    notify(error.message);
    return;
  }

  const storageKey = 'learnspace-quiz-progress:' + user.id + ':' + courseId + ':' + user.level + ':' + labNo;
  let stored = {};
  try {
    stored = JSON.parse(localStorage.getItem(storageKey) || '{}');
  } catch {
  }
  const validIds = new Set(questions.map(question => question.id));
  Object.keys(stored).forEach(key => {
    if (!validIds.has(Number(key))) delete stored[key];
  });
  const selected = new Map();
  questions.forEach(question => {
    const answerId = Number(stored[question.id]);
    if (question.answers.some(answer => Number(answer.id) === answerId)) {
      selected.set(question.id, answerId);
    } else {
      delete stored[question.id];
    }
  });
  const secondsLeft = questions.map(() => 30);
  let current = 0;
  let submitting = false;

  const unansweredIndex = () => questions.findIndex(question => !selected.has(question.id));
  const goToUnanswered = () => {
    const index = unansweredIndex();
    if (index < 0) return false;
    current = index;
    showQuestion();
    const feedback = document.querySelector('#quizFeedback');
    feedback.setAttribute('role', 'alert');
    feedback.textContent = tr('Answer all questions before submitting the quiz.');
    document.querySelector('#quizForm input[name="answer"]')?.focus();
    return true;
  };

  const showQuestion = () => {
    clearInterval(window.quizTimer);
    window.quizLanguageChange = () => showQuestion();
    const question = questions[current], saved = selected.get(question.id), last = current === questions.length - 1;
    const progress = Math.round((current + 1) / questions.length * 100);
    const options = question.answers.map(answer => '<label class="quiz-choice ' + (saved === answer.id ? 'selected' : '') + '"><input type="radio" name="answer" value="' + answer.id + '" ' +
      (saved === answer.id ? 'checked' : '') + '><span class="choice-mark"></span><span>' + esc(answer.text) + '</span></label>').join('');
    const feedback = saved ? 'Answer selected. Continue when you are ready.' : secondsLeft[current] === 0 ? 'Time is up. Select an answer to continue.' : 'Choose an answer to continue.';
    const nextButton = last ? '<button type="submit" class="btn primary" id="submitQuiz" ' + '' + '>Submit quiz</button>' :
      '<button type="button" class="btn primary" id="nextQuestion" ' + (!saved ? 'disabled' : '') + '>Next question</button>';
    const html = '<form id="quizForm" class="quiz-run"><div class="quiz-run-head"><div><span class="eyebrow">Question ' + (current + 1) + ' of ' + questions.length + '</span><h3>' +
      esc(questionPrompt(question)) + '</h3></div><div class="question-clock" aria-live="polite"><span>Time left</span><strong id="clockValue">' + secondsLeft[current] +
      '</strong><small>seconds</small></div></div><div class="quiz-progress" role="progressbar" aria-valuenow="' + progress + '" aria-valuemin="0" aria-valuemax="100"><i style="width:' + progress +
      '%"></i></div><div class="quiz-options">' + options + '</div><p class="quiz-feedback" id="quizFeedback" aria-live="polite">' + tr(feedback) +
      '</p><div class="modal-actions quiz-controls"><button type="button" class="btn" id="leaveQuiz">Leave quiz</button><button type="button" class="btn" id="previousQuestion" ' +
      (current === 0 ? 'disabled' : '') + '>Previous</button><span class="hint">' + selected.size + '/' + questions.length + ' answered</span>' + nextButton + '</div></form>';
    modal(tr('Quick check') + ' · ' + esc(course.title) + ' · Lab ' + labNo, html);
    const form = document.querySelector('#quizForm');
    if (last && unansweredIndex() >= 0) {
      const feedback = document.querySelector('#quizFeedback');
      feedback.setAttribute('role', 'alert');
      feedback.textContent = tr('Answer all questions before submitting the quiz.');
      feedback.insertAdjacentHTML('afterend', '<button type="button" class="btn" id="goToUnanswered">' + tr('Go to unanswered question') + '</button>');
      document.querySelector('#goToUnanswered').onclick = goToUnanswered;
    }
    document.querySelector('#leaveQuiz').onclick = () => {
      if (confirm(tr('Leave this quiz? Your progress in this part will be saved.'))) closeModal();
    };
    form.querySelectorAll('input[name="answer"]').forEach(input => input.onchange = () => {
      selected.set(question.id, Number(input.value));
      stored[question.id] = Number(input.value);
      localStorage.setItem(storageKey, JSON.stringify(stored));
      form.querySelectorAll('.quiz-choice').forEach(choice => choice.classList.toggle('selected', choice.querySelector('input').checked));
      document.querySelector('#quizFeedback').textContent = tr('Answer selected. Continue when you are ready.');
      const next = document.querySelector('#nextQuestion'), submit = document.querySelector('#submitQuiz');
      if (next) next.disabled = false;
      if (submit && unansweredIndex() < 0) {
        document.querySelector('#goToUnanswered')?.remove();
        document.querySelector('#quizFeedback').removeAttribute('role');
      }
      const count = form.querySelector('.quiz-controls .hint');
      if (count) count.textContent = selected.size + '/' + questions.length + ' ' + tr('answered');
    });
    document.querySelector('#previousQuestion').onclick = () => {
      if (current > 0) {
        current--;
        showQuestion();
      }
    };
    document.querySelector('#nextQuestion')?.addEventListener('click', () => {
      if (selected.has(question.id) && current < questions.length - 1) {
        current++;
        showQuestion();
      }
    });
    window.quizTimer = setInterval(() => {
      if (secondsLeft[current] > 0) {
        secondsLeft[current]--;
        document.querySelector('#clockValue').textContent = secondsLeft[current];
      }
      if (secondsLeft[current] === 0) {
        clearInterval(window.quizTimer);
        document.querySelector('#quizFeedback').textContent = tr('Time is up. Select an answer to continue.');
      }
    }, 1000);
    form.onsubmit = async event => {
      event.preventDefault();
      if (submitting || goToUnanswered()) return;
      submitting = true;
      const submit = document.querySelector('#submitQuiz');
      if (submit) submit.disabled = true;
      let result, board = [];
      try {
        result = await api('/courses/' + courseId + '/attempts', {
          method: 'POST', body: JSON.stringify({
            attemptId: attempt.attemptId, level: user.level, partNo: labNo,
            answers: questions.map(item => ({questionId: item.id, answerId: selected.get(item.id)}))
          })
        });
      } catch (error) {
        submitting = false;
        showQuestion();
        const feedback = document.querySelector('#quizFeedback');
        feedback.setAttribute('role', 'alert');
        feedback.textContent = tr(error.message);
        return;
      }
      clearInterval(window.quizTimer);
      window.quizTimer = null;
      window.quizLanguageChange = null;
      localStorage.removeItem(storageKey);
      // A failed refresh must not hide a successfully submitted result.
      try { await refreshData(); } catch (error) { notify(error.message); }
      try {
        board = await api('/courses/' + courseId + '/labs/' + labNo + '/leaderboard?difficulty=' + encodeURIComponent(user.level));
      } catch (error) { notify(error.message); }
      const own = board.find(entry => Number(entry.studentId) === Number(user.id));
      const score = result.score, details = result.details || [];
      const feedbackHtml = details.map((detail, index) => '<article class="answer-review-item ' + (detail.correct ? 'answer-correct' : 'answer-incorrect') + '" style="--delay:' + (index * 70) + 'ms"><div class="answer-review-head"><span class="answer-review-icon">' + (detail.correct ? '✓' : '!') + '</span><span class="answer-review-prompt">' + esc(questionPrompt(questions.find(q => q.id === detail.questionId)) || detail.prompt) + '</span><span class="answer-review-status">' + tr(detail.correct ? 'Correct' : 'Review needed') + '</span></div>' +
        (detail.explanation ? '<p class="answer-review-explanation">' + esc(detail.explanation) + '</p>' : '') + '<div class="answer-review-correct-answer"><small>' + tr('Correct answer:') + '</small><strong>' + esc(detail.correctAnswer || '') + '</strong></div></article>').join('');
      modal(tr('Your result'), quizResultHtml(course.title, labNo, score, questions.length, own, board, feedbackHtml, details.length, courseId));
      document.querySelector('#back .modal')?.classList.add('quiz-results-modal');
    };
  };
  showQuestion();
};

function studentsManagementPage() {
  const query = (filter || '').trim().toLowerCase();
  const rows = (db.students || []).filter(account => {
    if (!query) return true;
    const haystack = [account.displayName, account.login, account.email].filter(Boolean).join(' ').toLowerCase();
    return haystack.includes(query);
  });
  const body = rows.length
    ? rows.map(account => {
      const isAdminAccount = account.role === 'ADMIN';
      const attempts = (db.attempts || []).filter(item => item.studentId === account.id);
      const actions = isAdminAccount
        ? '<button class="btn" type="button" data-action="edit-student" data-id="' + account.id + '">' + esc(tr('Edit')) + '</button>'
        : '<button class="btn" type="button" data-action="edit-student" data-id="' + account.id + '">' + esc(tr('Edit')) + '</button>' +
          '<button class="btn" type="button" data-action="toggle-student" data-id="' + account.id + '">' + esc(tr(account.status === 'ACTIVE' ? 'Suspend' : 'Activate')) + '</button>' +
          '<button class="btn" type="button" data-action="set-password" data-id="' + account.id + '">' + esc(tr('Set password')) + '</button>';
      return '<tr>' +
        '<td><b>' + esc(account.displayName) + '</b></td>' +
        '<td><code>' + esc(account.login) + '</code></td>' +
        '<td>' + esc(account.email || '—') + '</td>' +
        '<td><span class="tag">' + esc(tr(isAdminAccount ? 'Admin' : 'Student')) + '</span></td>' +
        '<td>' + esc(label(account.level)) + '</td>' +
        '<td><span class="tag">' + esc(tr(account.status === 'ACTIVE' ? 'Active' : 'Suspended')) + '</span></td>' +
        '<td>' + attempts.length + '</td>' +
        '<td>' + avg(attempts) + '%</td>' +
        '<td><div class="table-actions">' + actions + '</div></td>' +
        '</tr>';
    }).join('')
    : '<tr><td colspan="9">' + empty(tr('No accounts match your search.')) + '</td></tr>';

  return '<div class="heading"><div><div class="eyebrow">People</div><h1>Student accounts</h1>' +
    '<p>Update usernames, names, emails, and progress for student and administrator accounts.</p></div></div>' +
    '<div class="filters"><input class="search" id="search" placeholder="Search by name, username, or email…" value="' + esc(filter) + '"></div>' +
    '<div class="panel table-wrap"><table class="table"><thead><tr>' +
    '<th>Learner</th><th>Username</th><th>Email</th><th>Role</th><th>Level</th><th>Status</th><th>Quizzes</th><th>Average</th><th></th>' +
    '</tr></thead><tbody>' + body + '</tbody></table></div>';
}

function bindStudentsPage() {
  document.querySelectorAll('#content [data-action]').forEach(button => {
    button.onclick = () => window.action(button.dataset.action, Number(button.dataset.id));
  });
  const searchInput = document.querySelector('#search');
  if (searchInput) {
    searchInput.oninput = event => {
      filter = event.target.value;
      const pos = event.target.selectionStart ?? filter.length;
      render();
      const nextInput = document.querySelector('#search');
      nextInput?.focus();
      nextInput?.setSelectionRange(pos, pos);
    };
  }
}

function editStudentModal(id) {
  const account = (db.students || []).find(item => Number(item.id) === Number(id));
  if (!account) return;
  const isAdminAccount = account.role === 'ADMIN';
  const usernameHint = isAdminAccount
    ? 'Administrator sign-in username is managed in server configuration.'
    : 'If you change the username, the student must sign in with the new username next time.';
  const statusField = isAdminAccount
    ? ''
    : '<div class="field"><label>Status</label><select name="status">' +
      '<option value="ACTIVE" ' + (account.status === 'ACTIVE' ? 'selected' : '') + '>Active</option>' +
      '<option value="SUSPENDED" ' + (account.status === 'SUSPENDED' ? 'selected' : '') + '>Suspended</option>' +
      '</select></div>';

  modal('Edit account',
    '<form id="editStudentForm" class="modal-form">' +
    '<div id="editStudentError" class="db-status err hidden" role="alert"></div>' +
    '<div class="field"><label>Username</label>' +
    '<input name="login" maxlength="100" value="' + esc(account.login || '') + '" ' + (isAdminAccount ? 'disabled' : 'required') + '>' +
    '<span class="hint">' + esc(usernameHint) + '</span></div>' +
    '<div class="field"><label>Display name</label>' +
    '<input name="displayName" maxlength="100" value="' + esc(account.displayName || '') + '" required></div>' +
    '<div class="field"><label>Email</label>' +
    '<input name="email" type="email" maxlength="180" value="' + esc(account.email || '') + '"></div>' +
    '<div class="field"><label>Difficulty level</label><select name="level">' +
    ['BEGINNER', 'INTERMEDIATE', 'ADVANCED'].map(x => '<option value="' + x + '" ' + (account.level === x ? 'selected' : '') + '>' + esc(label(x)) + '</option>').join('') +
    '</select></div>' +
    statusField +
    '<div class="modal-actions"><button type="button" class="btn" onclick="closeModal()">Cancel</button>' +
    '<button type="submit" class="btn primary">Save account</button></div></form>');

  document.querySelector('#editStudentForm').onsubmit = async event => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const submitBtn = event.currentTarget.querySelector('button[type="submit"]');
    if (submitBtn) submitBtn.disabled = true;
    const payload = {
      login: isAdminAccount ? account.login : String(form.get('login') || '').trim(),
      displayName: String(form.get('displayName') || '').trim(),
      email: String(form.get('email') || '').trim(),
      level: String(form.get('level') || account.level),
      status: isAdminAccount ? account.status : String(form.get('status') || account.status),
      role: account.role
    };
    try {
      await api('/students/' + id, {method: 'PUT', body: JSON.stringify(payload)});
      await window.refreshData();
      closeModal();
      notify('Account updated.');
      render();
    } catch (error) {
      const errorBox = document.querySelector('#editStudentError');
      if (errorBox) {
        errorBox.textContent = tr(error.message);
        errorBox.classList.remove('hidden');
      }
      notify(error.message);
      if (submitBtn) submitBtn.disabled = false;
    }
  };
}

window.profileModal = function () {
  const isAdminAccount = user.role === 'ADMIN';
  const usernameHint = isAdminAccount
    ? 'Administrator sign-in username is managed in server configuration.'
    : 'Your session will stay active after changing your username.';

  modal('Your profile',
    '<form id="profileForm" class="modal-form">' +
    '<div id="profileError" class="db-status err hidden" role="alert"></div>' +
    '<div class="field"><label>Username</label>' +
    '<input name="login" maxlength="100" value="' + esc(user.login || '') + '" ' + (isAdminAccount ? 'disabled' : 'required') + '>' +
    '<span class="hint">' + esc(usernameHint) + '</span></div>' +
    '<div class="field"><label>Display name</label>' +
    '<input name="name" maxlength="100" value="' + esc(user.displayName || '') + '" required></div>' +
    '<div class="field"><label>Email</label>' +
    '<input name="email" type="email" maxlength="180" value="' + esc(user.email || '') + '"></div>' +
    '<div class="field"><label>Difficulty level</label><select name="level">' +
    ['BEGINNER', 'INTERMEDIATE', 'ADVANCED'].map(x => '<option value="' + x + '" ' + (user.level === x ? 'selected' : '') + '>' + esc(label(x)) + '</option>').join('') +
    '</select></div>' +
    '<div class="hint">' + esc(tr(isAdminAccount ? 'Administrator' : 'Student')) + '</div>' +
    '<div class="modal-actions"><button type="button" class="btn" onclick="closeModal()">Cancel</button>' +
    '<button type="submit" class="btn primary">Save profile</button></div>' +
    '<button type="button" class="btn" id="switchUser">Sign out</button></form>');

  document.querySelector('#profileForm').onsubmit = async event => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const submitBtn = event.currentTarget.querySelector('button[type="submit"]');
    if (submitBtn) submitBtn.disabled = true;
    const payload = {
      login: isAdminAccount ? user.login : String(form.get('login') || '').trim(),
      displayName: String(form.get('name') || '').trim(),
      email: String(form.get('email') || '').trim(),
      level: String(form.get('level') || user.level)
    };
    try {
      const result = await api('/me', {method: 'PUT', body: JSON.stringify(payload)});
      if (result?.token && !isAdminAccount) {
        localStorage.setItem(STUDENT_TOKEN, result.token);
      }
      if (result?.profile) {
        user = {...user, ...result.profile, role: user.role};
        localStorage.setItem(USER, JSON.stringify(user));
      }
      await window.refreshData();
      const levelSelect = document.querySelector('#levelSelect');
      if (levelSelect) levelSelect.value = user.level;
      closeModal();
      notify('Profile updated.');
      render();
    } catch (error) {
      const errorBox = document.querySelector('#profileError');
      if (errorBox) {
        errorBox.textContent = tr(error.message);
        errorBox.classList.remove('hidden');
      }
      notify(error.message);
      if (submitBtn) submitBtn.disabled = false;
    }
  };

  document.querySelector('#switchUser').onclick = () => {
    localStorage.removeItem(USER);
    localStorage.removeItem(STUDENT_TOKEN);
    localStorage.removeItem('jwt');
    localStorage.removeItem('userInfo');
    sessionStorage.removeItem('learnspace-admin-token');
    document.cookie = 'brg-rend-token=; Path=/; Max-Age=0; SameSite=Lax';
    location.assign(user.role === 'ADMIN' ? '/admin' : '/login');
  };
};
