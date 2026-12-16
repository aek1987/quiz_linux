package dz.quiz.web.rest;

import dz.quiz.service.SessionCacheService;
import dz.quiz.service.dto.UserInfoDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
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

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v3/session")
@Profile("dev")
public class DemoSessionController {
    private static final long TOKEN_TTL_SECONDS = 3600;

    private final JwtEncoder jwtEncoder;
    private final SessionCacheService cacheService;
    private final String adminUsername;
    private final String adminPassword;
    private final String directorUsername;
    private final String directorPassword;

    public DemoSessionController(
            JwtEncoder jwtEncoder,
            SessionCacheService cacheService,
            @Value("${auth.username:admin}") String configuredUsername,
            @Value("${auth.password:quiz2026}") String configuredPassword,
            @Value("${auth.director-username:120676}") String directorUsername,
            @Value("${auth.director-password:quiz2026}") String directorPassword) {
        this.jwtEncoder = jwtEncoder;
        this.cacheService = cacheService;
        this.adminUsername = configuredUsername;
        this.adminPassword = configuredPassword;
        this.directorUsername = directorUsername;
        this.directorPassword = directorPassword;
    }

    @PostMapping("/demo-login")
    public Map<String, Object> login(@RequestBody DemoLoginRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password.");
        }

        if (adminUsername.equals(request.username()) && adminPassword.equals(request.password())) {
            return createSession(adminUsername, "Demo Admin", "admin@demo.local", List.of("ROLE_ADMIN", "ROLE_USER"), 1);
        }
        if (directorUsername.equals(request.username()) && directorPassword.equals(request.password())) {
            return createSession(directorUsername, "Director", "director@demo.local", List.of("ROLE_USER", "ROLE_PRESENTATION"), 2);
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password.");
    }

    private Map<String, Object> createSession(String username, String displayName, String email, List<String> authorities, long userId) {
        Instant now = Instant.now();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS512).build(),
                JwtClaimsSet.builder()
                        .issuer("https://brg-rend-demo.local")
                        .issuedAt(now)
                        .expiresAt(now.plusSeconds(TOKEN_TTL_SECONDS))
                        .subject(username)
                        .claim("auth", String.join(" ", authorities))
                        .claim("userId", userId)
                        .build()))
                .getTokenValue();

        UserInfoDto user = new UserInfoDto();
        user.setLogin(username);
        user.setFirstName(displayName);
        user.setEmail(email);
        user.setAuthorities(authorities);
        cacheService.put(token, user, TOKEN_TTL_SECONDS);
        return Map.of("token", token, "userInfo", user, "expiresIn", TOKEN_TTL_SECONDS);
    }

    public record DemoLoginRequest(String username, String password) {
    }
}
