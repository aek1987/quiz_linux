package dz.quiz.quiz;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import dz.quiz.config.mybatis.DbConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/quiz/database")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
public class QuizDatabaseController {
    private static final Logger LOG = LoggerFactory.getLogger(QuizDatabaseController.class);
    private static final byte[] SQLITE_MAGIC = "SQLite format 3\0".getBytes(StandardCharsets.US_ASCII);
    private static final long MIN_SQLITE_BYTES = 100L;
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final List<String> ALLOWED_EXTENSIONS = List.of(".sqlite", ".db", ".sqlite3");
    private static final List<String> REQUIRED_TABLES = List.of(
            "quiz_students",
            "quiz_courses",
            "quiz_questions",
            "quiz_answers",
            "quiz_attempts",
            "quiz_results",
            "quiz_notes",
            "quiz_account_credentials"
    );

    private final Object dbLock = new Object();
    private final DbConfig dbConfig;
    private final DataSource dataSource;
    private final QuizSchemaInitializer schemaInitializer;

    public QuizDatabaseController(DbConfig dbConfig, DataSource dataSource, QuizSchemaInitializer schemaInitializer) {
        this.dbConfig = dbConfig;
        this.dataSource = dataSource;
        this.schemaInitializer = schemaInitializer;
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return buildInfo();
    }

    @GetMapping("/download")
    public ResponseEntity<StreamingResponseBody> download() {
        Path activeFile = requireActiveDatabaseFile();
        Path snapshot;
        long sizeBytes;
        String fileName = buildDownloadFilename(activeFile);

        synchronized (dbLock) {
            if (!Files.isRegularFile(activeFile)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "The SQLite database file was not found on disk.");
            }
            try {
                snapshot = Files.createTempFile("learnspace-db-export-", ".sqlite");
                snapshotDatabase(activeFile, snapshot);
                sizeBytes = Files.size(snapshot);
            } catch (IOException | SQLException error) {
                LOG.error("Could not prepare SQLite database snapshot for download", error);
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not prepare the database file for download.");
            }
        }

        StreamingResponseBody body = outputStream -> {
            try (InputStream input = Files.newInputStream(snapshot)) {
                input.transferTo(outputStream);
            } finally {
                deleteQuietly(snapshot);
            }
        };

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(sizeBytes)
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(fileName, StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .body(body);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a non-empty SQLite database file.");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank() || !hasAllowedExtension(originalName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only .sqlite, .db, or .sqlite3 files are accepted.");
        }

        Path activeFile = requireActiveDatabaseFile();
        Path parentDir = activeFile.getParent();
        if (parentDir == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not determine the database directory.");
        }

        Path tempUpload = null;
        try {
            Files.createDirectories(parentDir);
            tempUpload = Files.createTempFile(parentDir, ".learnspace-upload-", ".sqlite.tmp");
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, tempUpload, StandardCopyOption.REPLACE_EXISTING);
            }

            validateSqliteFile(tempUpload);

            String backupName = null;
            synchronized (dbLock) {
                if (Files.isRegularFile(activeFile)) {
                    Path backupFile = parentDir.resolve(buildBackupFilename(activeFile));
                    snapshotDatabase(activeFile, backupFile);
                    backupName = backupFile.getFileName().toString();
                    checkpointWal();
                }

                replaceDatabaseFile(tempUpload, activeFile);
                tempUpload = null;
                evictPoolConnections();
                schemaInitializer.initialize();
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("status", "uploaded");
            response.put("fileName", activeFile.getFileName().toString());
            response.put("backupFile", backupName);
            response.put("info", buildInfo());
            return response;
        } catch (ResponseStatusException error) {
            throw error;
        } catch (IOException error) {
            LOG.error("Could not replace the SQLite database file", error);
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Could not replace the active SQLite file. Close any external database tool locking the file and try again.");
        } catch (SQLException error) {
            LOG.error("SQLite database error during upload replacement", error);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not finalize the uploaded SQLite database: " + error.getMessage());
        } finally {
            deleteQuietly(tempUpload);
        }
    }

    private Map<String, Object> buildInfo() {
        Optional<Path> maybeFile = dbConfig.resolveActiveDatabaseFile();
        Map<String, Object> info = new LinkedHashMap<>();
        if (maybeFile.isEmpty()) {
            info.put("fileBased", false);
            info.put("fileName", ":memory:");
            info.put("filePath", "");
            info.put("sizeBytes", 0L);
            info.put("lastModified", null);
        } else {
            Path file = maybeFile.get();
            boolean exists = Files.isRegularFile(file);
            info.put("fileBased", true);
            info.put("fileName", file.getFileName().toString());
            info.put("filePath", file.toString());
            try {
                info.put("sizeBytes", exists ? Files.size(file) : 0L);
                info.put("lastModified", exists ? Files.getLastModifiedTime(file).toInstant().toString() : null);
            } catch (IOException error) {
                info.put("sizeBytes", 0L);
                info.put("lastModified", null);
            }
        }

        try (Connection connection = dataSource.getConnection()) {
            info.put("courses", countTable(connection, "quiz_courses"));
            info.put("questions", countTable(connection, "quiz_questions"));
            info.put("students", countTable(connection, "quiz_students"));
            info.put("attempts", countTable(connection, "quiz_attempts"));
        } catch (SQLException error) {
            LOG.warn("Could not read SQLite table counts", error);
            info.put("courses", 0L);
            info.put("questions", 0L);
            info.put("students", 0L);
            info.put("attempts", 0L);
        }
        return info;
    }

    private long countTable(Connection connection, String tableName) {
        try (Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            return rows.next() ? rows.getLong(1) : 0L;
        } catch (SQLException error) {
            return 0L;
        }
    }

    private Path requireActiveDatabaseFile() {
        return dbConfig.resolveActiveDatabaseFile()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Database download and upload are only available for file-based SQLite databases."));
    }

    private boolean hasAllowedExtension(String filename) {
        String lower = filename.trim().toLowerCase(Locale.ROOT);
        return ALLOWED_EXTENSIONS.stream().anyMatch(lower::endsWith);
    }

    private void validateSqliteFile(Path candidate) {
        try {
            long size = Files.size(candidate);
            if (size < MIN_SQLITE_BYTES) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The uploaded file is too small to be a valid SQLite database.");
            }
            byte[] header = new byte[SQLITE_MAGIC.length];
            try (InputStream input = Files.newInputStream(candidate)) {
                int read = input.readNBytes(header, 0, header.length);
                if (read < SQLITE_MAGIC.length || !Arrays.equals(header, SQLITE_MAGIC)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The uploaded file is not a valid SQLite 3 database.");
                }
            }
        } catch (IOException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read the uploaded file.");
        }

        String candidateUrl = "jdbc:sqlite:" + candidate.toAbsolutePath().normalize();
        try (Connection connection = DriverManager.getConnection(candidateUrl);
             Statement statement = connection.createStatement()) {
            try (ResultSet check = statement.executeQuery("PRAGMA quick_check")) {
                if (!check.next() || !"ok".equalsIgnoreCase(check.getString(1))) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The uploaded SQLite database failed integrity verification.");
                }
            }

            Set<String> tables = new HashSet<>();
            try (ResultSet rows = statement.executeQuery("SELECT name FROM sqlite_master WHERE type='table'")) {
                while (rows.next()) {
                    tables.add(rows.getString(1).toLowerCase(Locale.ROOT));
                }
            }

            List<String> missing = new ArrayList<>();
            for (String required : REQUIRED_TABLES) {
                if (!tables.contains(required)) {
                    missing.add(required);
                }
            }
            if (!missing.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "The uploaded SQLite file is missing required LearnSpace tables: " + String.join(", ", missing));
            }
        } catch (SQLException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The uploaded file could not be opened as a valid SQLite database.");
        }
    }

    private void snapshotDatabase(Path sourceFile, Path targetFile) throws IOException, SQLException {
        Files.deleteIfExists(targetFile);
        String escapedTarget = targetFile.toAbsolutePath().normalize().toString().replace("'", "''");
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("VACUUM main INTO '" + escapedTarget + "'");
        } catch (SQLException vacuumError) {
            LOG.warn("VACUUM INTO failed for {}; falling back to checkpoint + file copy", targetFile, vacuumError);
            Files.deleteIfExists(targetFile);
            checkpointWal();
            Files.copy(sourceFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void checkpointWal() {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA wal_checkpoint(TRUNCATE)");
        } catch (SQLException error) {
            LOG.debug("WAL checkpoint skipped: {}", error.getMessage());
        }
    }

    private void replaceDatabaseFile(Path tempUpload, Path activeFile) throws IOException {
        Path walFile = activeFile.resolveSibling(activeFile.getFileName().toString() + "-wal");
        Path shmFile = activeFile.resolveSibling(activeFile.getFileName().toString() + "-shm");
        IOException lastError = null;

        for (int attempt = 1; attempt <= 6; attempt++) {
            evictPoolConnections();
            try {
                Files.deleteIfExists(walFile);
                Files.deleteIfExists(shmFile);
                try {
                    Files.move(tempUpload, activeFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException unsupported) {
                    Files.move(tempUpload, activeFile, StandardCopyOption.REPLACE_EXISTING);
                }
                return;
            } catch (IOException error) {
                lastError = error;
                LOG.warn("Attempt {} to replace SQLite database file failed: {}", attempt, error.getMessage());
                try {
                    Thread.sleep(250L);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw error;
                }
            }
        }
        throw lastError != null ? lastError : new IOException("Could not replace the SQLite database file.");
    }

    private void evictPoolConnections() {
        if (dataSource instanceof HikariDataSource hikari) {
            HikariPoolMXBean pool = hikari.getHikariPoolMXBean();
            if (pool != null) {
                pool.softEvictConnections();
            }
        }
    }

    private String buildDownloadFilename(Path activeFile) {
        String base = baseDatabaseName(activeFile);
        return base + "-" + LocalDateTime.now().format(TIMESTAMP_FORMAT) + ".sqlite";
    }

    private String buildBackupFilename(Path activeFile) {
        String base = baseDatabaseName(activeFile);
        return base + ".bak-" + LocalDateTime.now().format(TIMESTAMP_FORMAT) + ".sqlite";
    }

    private String baseDatabaseName(Path activeFile) {
        String raw = activeFile.getFileName().toString();
        String lower = raw.toLowerCase(Locale.ROOT);
        for (String ext : ALLOWED_EXTENSIONS) {
            if (lower.endsWith(ext)) {
                raw = raw.substring(0, raw.length() - ext.length());
                break;
            }
        }
        String sanitized = raw.replaceAll("[^A-Za-z0-9._-]", "_");
        return sanitized.isBlank() ? "quiz-database" : sanitized;
    }

    private void deleteQuietly(Path path) {
        if (path == null) return;
        try {
            Files.deleteIfExists(path);
        } catch (IOException error) {
            LOG.debug("Could not delete temporary file {}: {}", path, error.getMessage());
        }
    }
}
