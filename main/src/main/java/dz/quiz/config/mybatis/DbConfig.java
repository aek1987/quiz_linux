package dz.quiz.config.mybatis;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

@Configuration
public class DbConfig {

    @Value("${spring.datasource.jdbcUrl}")
    private String configuredJdbcUrl;

    @Value("${brg-rend.config-file:${user.home}/.brg-rend/config.json}")
    private String configFile;

    @Bean
    public DataSource dataSource() {
        String jdbcUrl = resolveJdbcUrl();
        ensureDatabaseDirectory(jdbcUrl);

        System.out.println("========== DATABASE CONFIGURATION ==========");
        System.out.println("DB_FILE = " + System.getenv("DB_FILE"));
        System.out.println("SQLite JDBC URL = " + jdbcUrl);
        System.out.println("============================================");

        return DataSourceBuilder.create()
                .driverClassName("org.sqlite.JDBC")
                .url(jdbcUrl)
                .build();
    }

    public String resolveJdbcUrl() {
        String jdbcUrl = configuredJdbcUrl;
        String environmentPath = System.getenv("DB_FILE");
        if (environmentPath != null && !environmentPath.isBlank()) {
            jdbcUrl = "jdbc:sqlite:" + Path.of(environmentPath).toAbsolutePath().normalize();
        } else {
            Path settings = Path.of(configFile);
            if (Files.isRegularFile(settings)) {
                try {
                    Map<?, ?> config = new ObjectMapper().readValue(settings.toFile(), Map.class);
                    Object savedPath = config.get("databaseFile");
                    if (savedPath instanceof String value && !value.isBlank()) {
                        jdbcUrl = "jdbc:sqlite:" + Path.of(value).toAbsolutePath().normalize();
                    }
                } catch (Exception e) {
                    throw new IllegalStateException("Cannot read database settings from " + settings, e);
                }
            }
        }
        return jdbcUrl;
    }

    public Optional<Path> resolveActiveDatabaseFile() {
        return resolveDatabaseFile(resolveJdbcUrl());
    }

    public Optional<Path> resolveDatabaseFile(String jdbcUrl) {
        String prefix = "jdbc:sqlite:";
        if (jdbcUrl == null || !jdbcUrl.startsWith(prefix)) return Optional.empty();

        String databaseLocation = jdbcUrl.substring(prefix.length()).trim();
        if (databaseLocation.isEmpty() || databaseLocation.equals(":memory:")
                || databaseLocation.startsWith("file::memory:")) return Optional.empty();

        int options = databaseLocation.indexOf('?');
        if (options >= 0 && databaseLocation.substring(options + 1).toLowerCase().contains("mode=memory")) return Optional.empty();
        if (options >= 0) databaseLocation = databaseLocation.substring(0, options);
        if (databaseLocation.startsWith("file:")) databaseLocation = databaseLocation.substring("file:".length());
        if (databaseLocation.matches("^/[A-Za-z]:/.*")) databaseLocation = databaseLocation.substring(1);
        if (databaseLocation.isBlank()) return Optional.empty();

        return Optional.of(Path.of(databaseLocation).toAbsolutePath().normalize());
    }

    private void ensureDatabaseDirectory(String jdbcUrl) {
        Optional<Path> databaseFile = resolveDatabaseFile(jdbcUrl);
        if (databaseFile.isEmpty()) return;
        Path parent = databaseFile.get().getParent();
        if (parent == null) return;
        try {
            Files.createDirectories(parent);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create SQLite database directory: " + parent, e);
        }
    }
}
