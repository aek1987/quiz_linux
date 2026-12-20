package dz.quiz.quiz;

import dz.quiz.quiz.QuizModels.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.text.Normalizer;
import java.util.Locale;

import java.util.List;

@Service
public class QuizService {
    private final QuizMapper mapper;

    public QuizService(QuizMapper mapper) {
        this.mapper = mapper;
    }

    public List<Course> courses(boolean admin) {
        return mapper.courses(admin);
    }

    public Course course(long id) {
        return mapper.course(id);
    }

    public List<Question> questions(Long courseId, String level, boolean answers) {
        return mapper.questions(courseId, level, answers);
    }

    public List<Question> studentQuestions(long courseId, String level, int partNo, long studentId) {
        return mapper.studentQuestions(courseId, level, partNo, studentId);
    }

    public List<PartProgress> partProgress(long courseId, String level, long studentId) {

        return mapper.partProgress(courseId, level, studentId);
    }

    public List<CourseLab> labs(long courseId) {
        return mapper.labs(courseId);
    }

    public CourseLab lab(long courseId, int labNo) {
        return mapper.lab(courseId, labNo);
    }

    public void createLab(long courseId, String title) {
        if (title == null || title.isBlank() || title.trim().length() > 120)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a lab title of 1 to 120 characters.");
        mapper.insertLab(courseId, title.trim());
    }

    public void activateLab(long courseId, int labNo, boolean activated) {
        CourseLab lab = mapper.lab(courseId, labNo);
        if (lab == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Lab not found.");
        if (labNo == 1 && !activated)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Lab 1 must remain active.");
        mapper.setLabActivated(courseId, labNo, activated);
    }

    public List<Student> students() {
        return mapper.students();
    }

    public Student student(String login, String name, String email) {
        mapper.insertStudent(login, name == null || name.isBlank() ? login : name, email);
        return mapper.studentByLogin(login);
    }

    public Student findStudent(String login) { return mapper.findStudentByLogin(login); }
    public Student studentById(long id) { return mapper.studentById(id); }

    public Student adminStudent(String login) {
        Student student = student(login, login, "");
        mapper.markStudentAdmin(student.id());
        return mapper.studentById(student.id());
    }

    @Transactional
    public Student registerStudent(String login, StudentRegistration input, String passwordHash) {
        String level = normalizeDifficulty(input.level());
        mapper.insertStudentAccount(login, input.displayName(), input.email(), level);
        Student student = mapper.studentByLogin(login);
        mapper.saveStudentPassword(student.id(), passwordHash);
        return mapper.studentByLogin(login);
    }

    public String studentPasswordHash(String login) { return mapper.studentPasswordHash(login); }
    public void resetStudentPassword(long studentId, String passwordHash) { mapper.updateStudentPassword(studentId, passwordHash); }

    public static String normalizeDifficulty(String value) {
        if (value == null || value.isBlank()) return "BEGINNER";
        String normalized = Normalizer.normalize(value.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "BEGINNER", "DEBUTANT" -> "BEGINNER";
            case "INTERMEDIATE", "INTERMEDIAIRE" -> "INTERMEDIATE";
            case "ADVANCED", "AVANCE" -> "ADVANCED";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid difficulty level.");
        };
    }

    public List<Attempt> attempts(Long studentId) {
        return attempts(studentId, null, null, null);
    }

    public List<Attempt> attempts(Long studentId, Long courseId, Long labId, String sort) {
        boolean sortBest = "best".equalsIgnoreCase(sort);
        return mapper.attempts(studentId, courseId, labId, sortBest);
    }

    public List<Note> notes(long studentId) {
        return mapper.notes(studentId);
    }

    public int averageScore(long studentId) {
        return mapper.averageScore(studentId);
    }

    public int attemptCount(long studentId) {
        return mapper.attemptCount(studentId);
    }

    @Transactional
    public void saveCourse(Long id, CourseInput input) {
        if (id == null) {
            mapper.insertCourse(input);
            Long courseId = mapper.lastCourseId();
            if (courseId != null) mapper.insertLab(courseId, "Lab 1");
        } else mapper.updateCourse(id, input);
    }

    public void deleteCourse(long id) {
        mapper.deleteCourse(id);
    }

    @Transactional
    public void saveQuestion(Long id, QuestionInput input) {
        int labNo = input.labNo() == null ? 1 : input.labNo();
        CourseLab lab = mapper.lab(input.courseId(), labNo);
        if (lab == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a lab that belongs to this course.");
        input = new QuestionInput(input.courseId(), labNo, normalizeDifficulty(input.difficulty()), input.prompt(), input.explanation(), input.answers());
        long questionId = id == null ? 0 : id;
        if (id == null) {
            mapper.insertQuestion(input, lab.id());
            questionId = mapper.lastQuestionId();
        } else {
            mapper.updateQuestion(id, input, lab.id());
            mapper.deleteAnswers(id);
        }
        int position = 0;
        for (AnswerOption answer : input.answers())
            mapper.insertAnswer(questionId, answer.text(), Boolean.TRUE.equals(answer.correct()), position++);
    }

    public void deleteQuestion(long id) {
        mapper.deleteQuestion(id);
        mapper.deleteAnswers(id);

    }

    public void saveProfile(long id, StudentInput input) {
        mapper.updateStudentProfile(id, input.displayName(), input.email(), normalizeDifficulty(input.level()));
    }

    public void updateStudent(long id, StudentInput input) {
        mapper.updateStudentAdmin(id, new StudentInput(input.login(), input.displayName(), input.email(), normalizeDifficulty(input.level()), input.status(), input.role()));
    }

    @Transactional
    public long startAttempt(long studentId, long courseId, String level, int partNo, long labId, int total) {
        mapper.insertAttempt(studentId, courseId, level, partNo, labId, total);
        return mapper.lastAttemptId();
    }

    public Attempt pendingAttempt(long id, long studentId, long courseId) {
        return mapper.pendingAttempt(id, studentId, courseId);
    }

    public List<LeaderboardEntry> leaderboard(long courseId, long labId, String level) {
        List<LeaderboardEntry> entries = mapper.leaderboard(courseId, labId, level);
        assignPlaces(entries);
        return entries;
    }

    public List<LeaderboardEntry> simulationLeaderboard(long courseId, long labId, String level, String loginPrefix, String emailPrefix) {
        List<LeaderboardEntry> entries = mapper.simulationLeaderboard(courseId, labId, level, loginPrefix, emailPrefix);
        assignPlaces(entries);
        return entries;
    }

    private void assignPlaces(List<LeaderboardEntry> entries) {
        for (int i = 0; i < entries.size(); i++) {
            LeaderboardEntry entry = entries.get(i);
            entry.setRank(i + 1);
            entry.setMedal(i == 0 ? "GOLD" : i == 1 ? "SILVER" : i == 2 ? "BRONZE" : "");
        }
    }

    public boolean correct(long questionId, long answerId) {
        return mapper.correctAnswer(questionId, answerId) == 1;
    }

    public boolean answerBelongsToQuestion(long questionId, long answerId) {
        return mapper.answerBelongsToQuestion(questionId, answerId) == 1;
    }

    public void saveResult(long attemptId, long questionId, Long answerId, boolean correct) {
        mapper.insertResult(attemptId, questionId, answerId, correct);
    }

    public void finishAttempt(long id, int score) {
        mapper.finishAttempt(id, score);
    }

    public void saveNote(long studentId, Long id, NoteInput input) {
        if (id == null) mapper.insertNote(studentId, input);
        else mapper.updateNote(id, studentId, input);
    }

    public void deleteNote(long studentId, long id) {
        mapper.deleteNote(id, studentId);
    }
}
