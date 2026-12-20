package dz.quiz.quiz;

import dz.quiz.quiz.QuizModels.*;
import dz.quiz.service.SessionCacheService;
import dz.quiz.service.dto.UserInfoDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/quiz")
@PreAuthorize("isAuthenticated()")
public class QuizController {
    private static final long STUDENT_TOKEN_TTL_SECONDS = 60L * 60 * 24 * 30;
    private final QuizService service;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final SessionCacheService cacheService;

    public QuizController(QuizService service, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder, SessionCacheService cacheService) {
        this.service = service;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.cacheService = cacheService;
    }

    private boolean admin(Authentication a) {
        return a.getAuthorities().stream().map(GrantedAuthority::getAuthority).anyMatch(x -> x.equals("ROLE_ADMIN") || x.equals("ADMIN"));
    }

    private Student profile(Authentication a) {
        return admin(a) ? service.adminStudent(a.getName()) : service.student(a.getName(), a.getName(), "");
    }

    @GetMapping("/courses")
    public List<Course> courses(Authentication a) {
        return service.courses(admin(a));
    }

    @GetMapping("/questions")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public List<Question> questions(@RequestParam(required = false) Long courseId, @RequestParam(required = false) String difficulty) {
        return service.questions(courseId, difficulty == null ? null : QuizService.normalizeDifficulty(difficulty), true);
    }

    @GetMapping("/courses/{courseId}/parts")
    public List<PartProgress> courseParts(@PathVariable long courseId, @RequestParam String difficulty, Authentication auth) {
        Student s = profile(auth);
//        difficulty = QuizService.normalizeDifficulty(difficulty);
        difficulty = null;
        if (admin(auth))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Student level mismatch.");
        Course course = service.course(courseId);
        if (course == null || course.published() != 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found.");
        return service.partProgress(courseId, difficulty, s.id());
    }

    @GetMapping("/courses/{courseId}/questions")
    public List<Question> courseQuestions(@PathVariable long courseId, @RequestParam(required = false) String difficulty, @RequestParam int part, Authentication auth) {
        Student s = profile(auth);
        if (admin(auth) || part < 1)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid quiz part or student level.");
        Course course = service.course(courseId);
        if (course == null || (course.published() != 1))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found.");
        CourseLab lab = service.lab(courseId, part);
        if (lab == null || lab.activated() != 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "This lab is not available.");
        List<Question> questions = service.studentQuestions(courseId, null, part, s.id());
        for (Question q : questions) {
            java.util.Collections.shuffle(q.answers());
            q.answers().replaceAll(a -> new Answer(a.id(), a.text(), null));
        }
        return questions;
    }

    @PostMapping("/courses")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public Map<String, String> createCourse(@RequestBody CourseInput input) {
        service.saveCourse(null, input);
        return Map.of("status", "created");
    }

    @PutMapping("/courses/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public Map<String, String> updateCourse(@PathVariable long id, @RequestBody CourseInput input) {
        service.saveCourse(id, input);
        return Map.of("status", "updated");
    }

    @GetMapping("/courses/{courseId}/labs")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public List<CourseLab> labs(@PathVariable long courseId) {
        if (service.course(courseId) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found.");
        return service.labs(courseId);
    }

    @PostMapping("/courses/{courseId}/labs")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public Map<String, String> createLab(@PathVariable long courseId, @RequestBody LabInput input) {
        if (service.course(courseId) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found.");
        service.createLab(courseId, input == null ? null : input.title());
        return Map.of("status", "created");
    }

    @PutMapping("/courses/{courseId}/labs/{labNo}/activation")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public Map<String, String> setLabActivation(@PathVariable long courseId, @PathVariable int labNo, @RequestBody LabActivationInput input) {
        if (service.course(courseId) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found.");
        if (input == null || input.activated() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose whether the lab is active.");
        service.activateLab(courseId, labNo, input.activated());
        return Map.of("status", "updated");
    }

    @DeleteMapping("/courses/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public void deleteCourse(@PathVariable long id) {
        service.deleteCourse(id);
    }

    @PostMapping("/questions")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public Map<String, String> createQuestion(@RequestBody QuestionInput input) {
        service.saveQuestion(null, input);
        return Map.of("status", "created");
    }

    @PutMapping("/questions/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public Map<String, String> updateQuestion(@PathVariable long id, @RequestBody QuestionInput input) {
        service.saveQuestion(id, input);
        return Map.of("status", "updated");
    }

    @DeleteMapping("/questions/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public ResponseEntity<Void> deleteQuestion(@PathVariable long id) {
        service.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth) {
        Student s = profile(auth);
        return Map.of("profile", s, "averageScore", service.averageScore(s.id()), "attemptCount", service.attemptCount(s.id()));
    }

    @PutMapping("/me")
    public Map<String, Object> updateMe(Authentication auth, @RequestBody StudentInput input) {
        Student current = profile(auth);
        boolean isAdmin = admin(auth);
        Student updated = service.saveProfile(current.id(), input, isAdmin);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("profile", updated);
        if (!isAdmin && !updated.login().equals(auth.getName())) {
            String token = reissueStudentToken(updated);
            response.put("token", token);
            response.put("expiresIn", STUDENT_TOKEN_TTL_SECONDS);
        }
        return response;
    }

    private String reissueStudentToken(Student student) {
        String login = student.login();
        Instant now = Instant.now();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS512).build(),
                JwtClaimsSet.builder()
                        .issuer("https://learnspace.local")
                        .issuedAt(now)
                        .expiresAt(now.plusSeconds(STUDENT_TOKEN_TTL_SECONDS))
                        .subject(login)
                        .claim("auth", "ROLE_USER")
                        .claim("student_password_authenticated", true)
                        .build())).getTokenValue();
        UserInfoDto userInfo = new UserInfoDto();
        userInfo.setLogin(login);
        userInfo.setFirstName(student.displayName());
        userInfo.setEmail(student.email());
        userInfo.setAuthorities(List.of("ROLE_USER"));
        cacheService.put(token, userInfo, STUDENT_TOKEN_TTL_SECONDS);
        return token;
    }

    @GetMapping("/me/notes")
    public List<Note> myNotes(Authentication auth) {
        return service.notes(profile(auth).id());
    }

    @GetMapping("/students")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public List<Student> students() {
        return service.students();
    }

    @PutMapping("/students/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public Map<String, Object> updateStudent(@PathVariable long id, @RequestBody StudentInput input) {
        Student updated = service.updateStudent(id, input);
        return Map.of("status", "updated", "student", updated);
    }

    @PutMapping("/students/{id}/password")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public Map<String, String> resetStudentPassword(@PathVariable long id, @RequestBody StudentPasswordReset input) {
        if (service.studentById(id) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found.");
        if (input == null || input.password() == null || input.password().length() < 8 || input.password().length() > 200)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a password with at least 8 characters.");
        service.resetStudentPassword(id, passwordEncoder.encode(input.password()));
        return Map.of("status", "password updated");
    }

    @GetMapping("/attempts")
    public List<Attempt> attempts(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long labId,
            @RequestParam(required = false) String sort,
            Authentication auth) {
        Student s = profile(auth);
        return service.attempts(admin(auth) ? null : s.id(), courseId, labId, sort);
    }

    @PostMapping("/courses/{courseId}/attempts/start")
    public Map<String, Object> start(@PathVariable long courseId, @RequestBody StartAttempt request, Authentication auth) {
        Student s = profile(auth);
        int labNo = request == null || request.partNo() == null ? 0 : request.partNo();
        String level = s.level();
        if (admin(auth) || !"ACTIVE".equals(s.status()) || labNo < 1)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid lab or student level.");
        Course course = service.course(courseId);
        if (course == null || course.published() != 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found.");
        CourseLab lab = service.lab(courseId, labNo);
        if (lab == null || lab.activated() != 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "This lab is not available.");
        List<Question> questions = service.studentQuestions(courseId, null, labNo, s.id());
        if (questions.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This lab has no questions at your level yet.");
        long attemptId = service.startAttempt(s.id(), courseId, level, labNo, lab.id(), questions.size());
        return Map.of("attemptId", attemptId);
    }

    @GetMapping("/courses/{courseId}/labs/{labNo}/leaderboard")
    public List<LeaderboardEntry> leaderboard(@PathVariable long courseId, @PathVariable int labNo, @RequestParam String difficulty, Authentication auth) {
        Student s = profile(auth);
        if (admin(auth))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Student level mismatch.");
        Course course = service.course(courseId);
        CourseLab lab = service.lab(courseId, labNo);
        if (course == null || course.published() != 1 || lab == null || lab.activated() != 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Lab not found.");
        return service.leaderboard(courseId, lab.id(), null);
    }

    @PostMapping("/courses/{courseId}/attempts")
    @Transactional
    public QuizResult submit(@PathVariable long courseId, @RequestBody SubmitAttempt request, Authentication auth) {
        Student s = profile(auth);
        if (admin(auth) || !"ACTIVE".equals(s.status()) || request == null || request.answers() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid quiz submission.");
        String level = s.level();
        int labNo = request.partNo() == null ? 0 : request.partNo();
        Course course = service.course(courseId);
        if (course == null || course.published() != 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found.");
        if (labNo < 1)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a valid lab.");
        CourseLab lab = service.lab(courseId, labNo);
        if (lab == null || lab.activated() != 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "This lab is not available.");
        List<Question> qs = service.studentQuestions(courseId, null, labNo, s.id());
        if (qs.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Answer every question in this lab.");
        if (request.attemptId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start the lab before submitting answers.");
        Attempt attempt = service.pendingAttempt(request.attemptId(), s.id(), courseId);
        if (attempt == null || attempt.partNo() != labNo  || attempt.total() != qs.size())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This lab attempt is no longer valid.");
        Set<Long> questionIds = new HashSet<>();
        qs.forEach(q -> questionIds.add(q.id()));
        Map<Long, AnswerInput> answersByQuestion = new java.util.LinkedHashMap<>();
        for (AnswerInput answer : request.answers()) {
            if (answer == null || answer.questionId() == null || answer.answerId() == null
                    || !questionIds.contains(answer.questionId())
                    || !service.answerBelongsToQuestion(answer.questionId(), answer.answerId()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select a valid answer for each question.");
            // A repeated question uses the last supplied answer.
            answersByQuestion.put(answer.questionId(), answer);
        }
        if (answersByQuestion.size() != questionIds.size())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Answer every question in this lab.");
        int score = 0;
        List<QuestionFeedback> details = new java.util.ArrayList<>();
        for (AnswerInput answer : answersByQuestion.values()) {
            boolean correct = service.correct(answer.questionId(), answer.answerId());
            if (correct) score++;
            service.saveResult(attempt.id(), answer.questionId(), answer.answerId(), correct);
            Question question = qs.stream().filter(q -> q.id().equals(answer.questionId())).findFirst().orElseThrow();
            String correctAnswer = question.answers().stream().filter(a -> Boolean.TRUE.equals(a.correct())).map(Answer::text).findFirst().orElse("");
            details.add(new QuestionFeedback(question.id(), question.prompt(), correct, question.explanation(), correctAnswer));
        }
        service.finishAttempt(attempt.id(), score);
        return new QuizResult(score, qs.size(), details);
    }

    public record LabInput(String title) {
    }

    public record LabActivationInput(Boolean activated) {
    }

    @GetMapping("/notes")
    public List<Note> notes(Authentication auth) {
        return service.notes(profile(auth).id());
    }

    @PostMapping("/notes")
    public Map<String, String> addNote(Authentication auth, @RequestBody NoteInput input) {
        service.saveNote(profile(auth).id(), null, input);
        return Map.of("status", "created");
    }

    @PutMapping("/notes/{id}")
    public Map<String, String> updateNote(Authentication auth, @PathVariable long id, @RequestBody NoteInput input) {
        service.saveNote(profile(auth).id(), id, input);
        return Map.of("status", "updated");
    }

    @DeleteMapping("/notes/{id}")
    public ResponseEntity<Void> deleteNote(Authentication auth, @PathVariable long id) {
        service.deleteNote(profile(auth).id(), id);
        return ResponseEntity.noContent().build();

    }

}



