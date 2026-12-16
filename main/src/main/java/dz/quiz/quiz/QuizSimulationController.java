package dz.quiz.quiz;

import dz.quiz.quiz.QuizModels.Answer;
import dz.quiz.quiz.QuizModels.Course;
import dz.quiz.quiz.QuizModels.CourseLab;
import dz.quiz.quiz.QuizModels.LeaderboardEntry;
import dz.quiz.quiz.QuizModels.Question;
import dz.quiz.quiz.QuizModels.Student;
import dz.quiz.quiz.QuizModels.StudentRegistration;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/quiz/simulation")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
public class QuizSimulationController {
    private static final String LOGIN_PREFIX = "__learnspace_sim_";
    private static final String EMAIL_PREFIX = "simulation+";
    private static final String TEST_PASSWORD = "Test1234!";
    private static final int STUDENT_COUNT = 10;

    private final QuizService service;
    private final QuizMapper mapper;
    private final PasswordEncoder passwordEncoder;

    public QuizSimulationController(QuizService service, QuizMapper mapper, PasswordEncoder passwordEncoder) {
        this.service = service;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    @Transactional
    public Map<String, Object> run(@RequestBody SimulationInput input) {
        if (input == null || input.courseId() == null || input.labNo() == null || input.difficulty() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a course, lab, and difficulty.");

        String difficulty = QuizService.normalizeDifficulty(input.difficulty());
        Course course = service.course(input.courseId());
        if (course == null || course.published() == null || course.published() != 1)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a published course.");
        CourseLab lab = service.lab(course.id(), input.labNo());
        if (lab == null || lab.activated() == null || lab.activated() != 1)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Activate the selected lab before running the simulation.");

        List<Question> questions = service.questions(course.id(), difficulty, true).stream()
                .filter(question -> question.partNo() != null && question.partNo().intValue() == input.labNo().intValue())
                .toList();
        if (questions.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The selected lab has no questions at this difficulty.");
        for (Question question : questions) {
            List<Answer> answers = question.answers() == null ? List.of() : question.answers();
            if (answers.stream().noneMatch(answer -> Boolean.TRUE.equals(answer.correct()))
                    || answers.stream().noneMatch(answer -> !Boolean.TRUE.equals(answer.correct())))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Every question needs one correct and one incorrect answer for the simulation.");
        }

        String runId = UUID.randomUUID().toString();
        String loginPrefix = LOGIN_PREFIX + runId + "-";
        String emailPrefix = emailPrefix(runId);
        List<Long> studentIds = new ArrayList<>();
        for (int index = 0; index < STUDENT_COUNT; index++) {
            String suffix = String.format(Locale.ROOT, "%02d", index + 1);
            String login = loginPrefix + suffix;
            String displayName = "Simulation Student " + suffix;
            String email = emailPrefix + suffix + "@example.invalid";
            Student student = service.registerStudent(login,
                    new StudentRegistration(displayName, email, difficulty, null),
                    passwordEncoder.encode(TEST_PASSWORD));
            studentIds.add(student.id());

            int total = questions.size();
            int score = total - (index * total / STUDENT_COUNT);
            long durationMs = 35_000L + index * 5_000L;
            long attemptId = service.startAttempt(student.id(), course.id(), difficulty, lab.labNo(), lab.id(), total);
            for (int questionIndex = 0; questionIndex < total; questionIndex++) {
                Question question = questions.get(questionIndex);
                boolean correct = questionIndex < score;
                Answer selected = question.answers().stream()
                        .filter(answer -> Boolean.TRUE.equals(answer.correct()) == correct)
                        .findFirst().orElseThrow();
                service.saveResult(attemptId, question.id(), selected.id(), correct);
            }
            mapper.finishSimulationAttempt(attemptId, score, durationMs);
        }

        mapper.insertSimulationRun(runId, course.id(), lab.id(), lab.labNo(), difficulty);
        return result(runId, studentIds.size(), TEST_PASSWORD);
    }

    @GetMapping("/{runId}")
    public Map<String, Object> view(@PathVariable String runId) {
        return result(canonicalRunId(runId), STUDENT_COUNT, TEST_PASSWORD);
    }

    @DeleteMapping("/{runId}")
    @Transactional
    public Map<String, Object> reset(@PathVariable String runId) {
        String id = canonicalRunId(runId);
        Map<String, Object> run = mapper.simulationRun(id);
        if (run == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Simulation run not found.");
        String loginPrefix = LOGIN_PREFIX + id + "-";
        String emailPrefix = emailPrefix(id);
        mapper.deleteSimulationResults(loginPrefix, emailPrefix);
        mapper.deleteSimulationAttempts(loginPrefix, emailPrefix);
        mapper.deleteSimulationNotes(loginPrefix, emailPrefix);
        mapper.deleteSimulationCredentials(loginPrefix, emailPrefix);
        int deletedStudents = mapper.deleteSimulationStudents(loginPrefix, emailPrefix);
        mapper.deleteSimulationRun(id);
        return Map.of("deletedStudents", deletedStudents, "status", "reset");
    }

    private Map<String, Object> result(String runId, int studentCount, String password) {
        Map<String, Object> run = mapper.simulationRun(runId);
        if (run == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Simulation run not found.");
        long courseId = ((Number) run.get("courseId")).longValue();
        long labId = ((Number) run.get("labId")).longValue();
        int labNo = ((Number) run.get("labNo")).intValue();
        String difficulty = String.valueOf(run.get("difficulty"));
        List<LeaderboardEntry> standings = service.simulationLeaderboard(courseId, labId, difficulty,
                LOGIN_PREFIX + runId + "-", emailPrefix(runId));
        Course course = service.course(courseId);
        return Map.of("runId", runId, "studentCount", studentCount, "simulationPassword", password,
                "courseId", courseId, "courseTitle", course == null ? "Course" : course.title(),
                "labNo", labNo, "difficulty", difficulty, "standings", standings);
    }

    private String canonicalRunId(String value) {
        try {
            return UUID.fromString(value).toString();
        } catch (Exception invalid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid simulation run ID.");
        }
    }

    private String emailPrefix(String runId) {
        return EMAIL_PREFIX + runId + "-";
    }

    public record SimulationInput(Long courseId, Integer labNo, String difficulty) {
    }
}
