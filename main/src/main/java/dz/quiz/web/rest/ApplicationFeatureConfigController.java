package dz.quiz.web.rest;

import dz.quiz.service.ApplicationFeatureConfigService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApplicationFeatureConfigController {
    private final ApplicationFeatureConfigService configService;

    public ApplicationFeatureConfigController(ApplicationFeatureConfigService configService) {
        this.configService = configService;
    }

    @GetMapping("/app-features")
    public Map<String, Boolean> getPublicFeatures() {
        return configService.getFeatures();
    }

    @GetMapping("/admin/app-config/status")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Map<String, Object> getConfigStatus() {
        return Map.of("passwordConfigured", configService.hasConfigPassword());
    }

    @PostMapping("/admin/app-config/unlock")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Map<String, Boolean> unlock(@RequestBody PasswordRequest request) {
        if (request == null || !configService.verifyOrInitializePassword(request.password())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Mot de passe de configuration invalide (10 caractères minimum).");
        }
        return configService.getFeatures();
    }

    @PutMapping("/admin/app-config/features")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Map<String, Boolean> save(@RequestHeader("X-Config-Password") String password,
            @RequestBody Map<String, Boolean> features) {
        if (!configService.hasConfigPassword() || !configService.verifyOrInitializePassword(password)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Déverrouillez la configuration avec le mot de passe secondaire.");
        }
        try {
            return configService.saveFeatures(features);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    public record PasswordRequest(String password) {}
}
