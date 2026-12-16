package dz.quiz.quiz;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Ensures additive quiz schema changes exist after Flyway has applied data migrations.
 */
@Component
@DependsOnDatabaseInitialization
public class QuizSchemaInitializer {
    private final DataSource dataSource;

    public QuizSchemaInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @PostConstruct
    public void initialize() {
        try (Connection connection = dataSource.getConnection()) {
            if (!tableExists(connection, "quiz_courses") || !tableExists(connection, "quiz_questions")
                    || !tableExists(connection, "quiz_attempts")) return;

            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS quiz_labs (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            course_id INTEGER NOT NULL REFERENCES quiz_courses(id) ON DELETE CASCADE,
                            lab_no INTEGER NOT NULL CHECK (lab_no >= 1),
                            title TEXT NOT NULL,
                            activated INTEGER NOT NULL DEFAULT 0 CHECK (activated IN (0, 1)),
                            created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            UNIQUE(course_id, lab_no)
                        )
                        """);
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS quiz_simulation_runs (
                            run_id TEXT PRIMARY KEY,
                            course_id INTEGER NOT NULL,
                            lab_id INTEGER NOT NULL,
                            lab_no INTEGER NOT NULL,
                            difficulty TEXT NOT NULL,
                            created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
                        )
                        """);
            }

            addColumnIfMissing(connection, "quiz_questions", "lab_id",
                    "INTEGER REFERENCES quiz_labs(id) ON DELETE CASCADE");
            addColumnIfMissing(connection, "quiz_attempts", "lab_id",
                    "INTEGER REFERENCES quiz_labs(id) ON DELETE CASCADE");
            addColumnIfMissing(connection, "quiz_attempts", "duration_ms",
                    "INTEGER NOT NULL DEFAULT 0");

            seedLabs(connection);
            backfillLabReferences(connection);
            backfillAttemptDurations(connection);

            try (Statement statement = connection.createStatement()) {
                statement.execute("CREATE INDEX IF NOT EXISTS idx_quiz_questions_lab ON quiz_questions(lab_id, difficulty)");
                statement.execute("CREATE INDEX IF NOT EXISTS idx_quiz_attempts_lab_rank ON quiz_attempts(course_id, lab_id, difficulty, completed_at, duration_ms)");
            }
        } catch (SQLException failure) {
            throw new IllegalStateException("Could not initialize the SQLite quiz schema.", failure);
        }
    }

    private boolean tableExists(Connection connection, String table) throws SQLException {
        try (var query = connection.prepareStatement("SELECT 1 FROM sqlite_master WHERE type='table' AND name=?")) {
            query.setString(1, table);
            try (ResultSet rows = query.executeQuery()) {
                return rows.next();
            }
        }
    }

    private void addColumnIfMissing(Connection connection, String table, String column, String definition) throws SQLException {
        if (columnExists(connection, table, column)) return;
        try (Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }

    private boolean columnExists(Connection connection, String table, String column) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet columns = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (columns.next()) {
                if (column.equalsIgnoreCase(columns.getString("name"))) return true;
            }
            return false;
        }
    }

    private void seedLabs(Connection connection) throws SQLException {
        String insert = """
                INSERT OR IGNORE INTO quiz_labs(course_id, lab_no, title, activated)
                SELECT c.id, n.lab_no,
                       CASE WHEN c.title='Linux System Administration' THEN
                           CASE n.lab_no WHEN 1 THEN 'Linux Foundations' WHEN 2 THEN 'Users and Services'
                                WHEN 3 THEN 'Networking and Security' WHEN 4 THEN 'Web Services' END
                           ELSE 'Lab ' || n.lab_no END,
                       CASE WHEN n.lab_no=1 THEN 1 ELSE 0 END
                FROM quiz_courses c
                CROSS JOIN (SELECT 1 AS lab_no UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4) n
                """;
        try (Statement statement = connection.createStatement()) {
            statement.execute(insert);
            statement.execute("""
                    INSERT OR IGNORE INTO quiz_labs(course_id, lab_no, title, activated)
                    SELECT id, 5, 'Apache and Virtual Hosts', 0 FROM quiz_courses
                    WHERE title='Linux System Administration'
                    """);
            statement.execute("""
                    INSERT OR IGNORE INTO quiz_labs(course_id, lab_no, title, activated)
                    SELECT id, 6, 'Backup and Recovery', 0 FROM quiz_courses
                    WHERE title='Linux System Administration'
                    """);
        }
    }

    private void backfillLabReferences(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            if (columnExists(connection, "quiz_questions", "part_no")) {
                statement.executeUpdate("""
                        UPDATE quiz_questions SET lab_id=(
                            SELECT l.id FROM quiz_labs l
                            WHERE l.course_id=quiz_questions.course_id AND l.lab_no=quiz_questions.part_no
                        ) WHERE lab_id IS NULL
                        """);
            }
            if (columnExists(connection, "quiz_attempts", "part_no")) {
                statement.executeUpdate("""
                        UPDATE quiz_attempts SET lab_id=(
                            SELECT l.id FROM quiz_labs l
                            WHERE l.course_id=quiz_attempts.course_id AND l.lab_no=quiz_attempts.part_no
                        ) WHERE lab_id IS NULL
                        """);
            }
        }
    }

    private void backfillAttemptDurations(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    UPDATE quiz_attempts
                    SET duration_ms=MAX(1,CAST((julianday(completed_at)-julianday(started_at))*86400000 AS INTEGER))
                    WHERE completed_at IS NOT NULL AND duration_ms=0
                    """);
        }
    }
}
