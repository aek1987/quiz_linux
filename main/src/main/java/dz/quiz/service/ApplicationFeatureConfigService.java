package dz.quiz.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

@Service("appFeatureConfig")
public class ApplicationFeatureConfigService {
    private static final String FEATURES_KEY = "applicationFeatures";
    private static final String PASSWORD_HASH_KEY = "applicationConfigPasswordHash";
    private static final Map<String, Boolean> DEFAULTS = Map.of(
            "poiMarkerMoveEnabled", true,
            "arrowEnabled", true,
            "rendementEnabled", true,
            "rendementDeleteEnabled", false,
            "chatbotEnabled", true);

    private final ObjectMapper objectMapper;
    private final PasswordEncoder passwordEncoder;
    private final Path configPath;

    public ApplicationFeatureConfigService(ObjectMapper objectMapper, PasswordEncoder passwordEncoder,
            @Value("${brg-rend.config-file:${user.home}/.brg-rend/config.json}") String configFile) {
        this.objectMapper = objectMapper;
        this.passwordEncoder = passwordEncoder;
        this.configPath = Path.of(configFile).toAbsolutePath().normalize();
    }

    public synchronized Map<String, Boolean> getFeatures() {
        Map<String, Object> config = readConfig();
        Map<String, Boolean> result = new LinkedHashMap<>(DEFAULTS);
        Object stored = config.get(FEATURES_KEY);
        if (stored instanceof Map<?, ?> values) {
            DEFAULTS.forEach((key, fallback) -> {
                Object value = values.get(key);
                if (value instanceof Boolean enabled) result.put(key, enabled);
            });
        }
        return result;
    }

    public boolean isEnabled(String key) {
        return Boolean.TRUE.equals(getFeatures().get(key));
    }

    public synchronized Map<String, Boolean> saveFeatures(Map<String, Boolean> features) {
        if (features == null || !features.keySet().containsAll(DEFAULTS.keySet())) {
            throw new IllegalArgumentException("All application feature settings are required.");
        }
        Map<String, Object> config = readConfig();
        Map<String, Boolean> sanitized = new LinkedHashMap<>();
        DEFAULTS.keySet().forEach(key -> sanitized.put(key, Boolean.TRUE.equals(features.get(key))));
        config.put(FEATURES_KEY, sanitized);
        writeConfig(config);
        return sanitized;
    }

    public synchronized boolean hasConfigPassword() {
        Object value = readConfig().get(PASSWORD_HASH_KEY);
        return value instanceof String hash && !hash.isBlank();
    }

    public synchronized boolean verifyOrInitializePassword(String password) {
        if (password == null || password.length() < 10 || password.length() > 200) return false;
        Map<String, Object> config = readConfig();
        Object stored = config.get(PASSWORD_HASH_KEY);
        if (stored instanceof String hash && !hash.isBlank()) return passwordEncoder.matches(password, hash);
        config.put(PASSWORD_HASH_KEY, passwordEncoder.encode(password));
        writeConfig(config);
        return true;
    }

    private Map<String, Object> readConfig() {
        if (!Files.isRegularFile(configPath)) return new LinkedHashMap<>();
        try {
            return objectMapper.readValue(configPath.toFile(), new TypeReference<>() {});
        } catch (IOException e) {
            throw new IllegalStateException("The application configuration cannot be read.", e);
        }
    }

    private void writeConfig(Map<String, Object> config) {
        try {
            Path parent = configPath.getParent();
            if (parent != null) Files.createDirectories(parent);
            Path temporary = Files.createTempFile(parent, "app-config-", ".tmp");
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(temporary.toFile(), config);
            try {
                Files.move(temporary, configPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException e) {
                Files.move(temporary, configPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("The application configuration cannot be saved.", e);
        }
    }
}
