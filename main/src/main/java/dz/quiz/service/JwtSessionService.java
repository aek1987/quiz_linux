package dz.quiz.service;

import dz.quiz.service.dto.UserInfoDto;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class JwtSessionService {

    private final SessionCacheService cacheService;
    private final RestTemplate restTemplate;
    private final JwtDecoder jwtDecoder;

    public JwtSessionService(SessionCacheService cacheService, JwtDecoder jwtDecoder) {
        this.cacheService = cacheService;
        this.jwtDecoder = jwtDecoder;
        this.restTemplate = new RestTemplate();
    }

    public UserInfoDto verifyAndCreateSession(String token) {
        Jwt jwt = null;
        try {
            jwt = jwtDecoder.decode(token);
        } catch (org.springframework.security.oauth2.jwt.JwtException ignored) {
            // Tokens from the upstream identity provider are checked through its account endpoint below.
        }
        String decodedIssuer = jwt == null || jwt.getIssuer() == null ? null : jwt.getIssuer().toString();
        if ("https://learnspace.local".equals(decodedIssuer) && !Boolean.TRUE.equals(jwt.getClaim("student_password_authenticated"))) {
            throw new IllegalArgumentException("This student session predates password protection. Sign in with a password.");
        }

        // 1. Check cache first
        UserInfoDto cached = cacheService.get(token);
        if (cached != null) {
            createLocalSession(cached);
            return cached;
        }

        try {
            String issuer = decodedIssuer;
            if ("https://learnspace.local".equals(issuer) || "https://brg-rend-demo.local".equals(issuer)) {
                String login = jwt.getSubject();
                List<String> authorities = jwt.getClaimAsString("auth") == null ? List.of("ROLE_USER") :
                        List.of(jwt.getClaimAsString("auth").split(" "));
                UserInfoDto userInfo = new UserInfoDto();
                userInfo.setLogin(login);
                userInfo.setFirstName(login);
                userInfo.setAuthorities(authorities);
                cacheService.put(token, userInfo, Math.max(1, jwt.getExpiresAt().getEpochSecond() - java.time.Instant.now().getEpochSecond()));
                createLocalSession(userInfo);
                return userInfo;
            }
        } catch (org.springframework.security.oauth2.jwt.JwtException ignored) {
            // Tokens from the upstream identity provider are verified by its account endpoint below.
        }

        // 2. Call JHipster server once
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<UserInfoDto> response = restTemplate.exchange(
                "http://localhost:82/api/account",
                HttpMethod.GET,
                entity,
                UserInfoDto.class
        );

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            UserInfoDto userInfo = response.getBody();

            // Cache for 5 min
            cacheService.put(token, userInfo, 300);

            // Create local session
            createLocalSession(userInfo);
            return userInfo;
        } else {
            throw new RuntimeException("Invalid token");
        }
    }

    private void createLocalSession(UserInfoDto userInfo) {
        List<GrantedAuthority> authorities = userInfo.getAuthorities().stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userInfo.getLogin(), null, authorities);

        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
