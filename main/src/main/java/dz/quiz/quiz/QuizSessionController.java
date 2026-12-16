package dz.quiz.quiz;

import dz.quiz.quiz.QuizModels.Student;
import dz.quiz.quiz.QuizModels.StudentRegistration;
import dz.quiz.quiz.QuizModels.StudentLogin;
import dz.quiz.service.SessionCacheService;
import dz.quiz.service.dto.UserInfoDto;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.dao.DuplicateKeyException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/quiz/session")
public class QuizSessionController {
    private static final Logger LOG = LoggerFactory.getLogger(QuizSessionController.class);
    private static final long TOKEN_TTL_SECONDS = 60L * 60 * 24 * 30;
    private final QuizService service;
    private final JwtEncoder jwtEncoder;
    private final SessionCacheService cacheService;
    private final PasswordEncoder passwordEncoder;

    public QuizSessionController(QuizService service, JwtEncoder jwtEncoder, SessionCacheService cacheService, PasswordEncoder passwordEncoder) {
        this.service = service;
        this.jwtEncoder = jwtEncoder;
        this.cacheService = cacheService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping({"/student", "/student/login"})
    public Map<String, Object> login(@RequestBody StudentLogin request) {
        if (request == null || request.username() == null || request.password() == null) {
            LOG.debug("Student login rejected: missing username or password field");
            throw invalidCredentials();
        }
        String login = request.username().trim();
        if (login.isEmpty()) {
            LOG.debug("Student login rejected: username is blank");
            throw invalidCredentials();
        }
        Student student = service.findStudent(login);
        if (student == null) {
            LOG.debug("Student login rejected: no student account matched the supplied username");
            throw invalidCredentials();
        }
        String passwordHash = service.studentPasswordHash(login);
        if (passwordHash == null) {
            LOG.debug("Student login rejected: studentId={} has no stored password credential", student.id());
            throw invalidCredentials();
        }
        if (!passwordEncoder.matches(request.password(), passwordHash)) {
            LOG.debug("Student login rejected: password did not match for studentId={}", student.id());
            throw invalidCredentials();
        }
        if (!"ACTIVE".equals(student.status())) {
            LOG.debug("Student login rejected: studentId={} has status={}", student.id(), student.status());
            throw invalidCredentials();
        }
        if ("ADMIN".equals(student.role())) {
            LOG.debug("Student login rejected: studentId={} is an admin account; use the admin sign-in", student.id());
            throw invalidCredentials();
        }
        LOG.debug("Student login accepted: studentId={}", student.id());
        return issueToken(student);
    }

    @PostMapping("/student/register")
    public Map<String, Object> register(@RequestBody StudentRegistration request) {
        if (request == null || request.displayName() == null || request.displayName().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A username is required.");
        if (request.password() == null || request.password().length() < 8 || request.password().length() > 200) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a password with at least 8 characters.");
        String login = request.displayName().trim();
        if (login.length() > 100 || "admin".equalsIgnoreCase(login) || login.toLowerCase(java.util.Locale.ROOT).startsWith("__learnspace_sim_"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This username is not available.");
        String level = QuizService.normalizeDifficulty(request.level());
        Student student;
        try {
            student = service.registerStudent(login, new StudentRegistration(login, request.email(), level, null), passwordEncoder.encode(request.password()));
        } catch (DuplicateKeyException duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This username is already registered.");
        }
        return issueToken(student);
    }

    private Map<String,Object> issueToken(Student student) {
        if (!"ACTIVE".equals(student.status()) || "ADMIN".equals(student.role())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This student account cannot sign in.");
        String login = student.login();
        Instant now = Instant.now();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS512).build(), JwtClaimsSet.builder().issuer("https://learnspace.local").issuedAt(now).expiresAt(now.plusSeconds(TOKEN_TTL_SECONDS)).subject(login).claim("auth", "ROLE_USER").claim("student_password_authenticated", true).build())).getTokenValue();
        UserInfoDto userInfo = new UserInfoDto();
        userInfo.setLogin(login); userInfo.setFirstName(student.displayName()); userInfo.setEmail(student.email()); userInfo.setAuthorities(List.of("ROLE_USER"));
        cacheService.put(token, userInfo, TOKEN_TTL_SECONDS);
        return Map.of("token", token, "student", student, "expiresIn", TOKEN_TTL_SECONDS);
    }

    private ResponseStatusException invalidCredentials() { return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password."); }
}


