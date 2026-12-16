-- Ensure databases that already applied the original quiz schema have the student credential table.
CREATE TABLE IF NOT EXISTS quiz_account_credentials
(
    student_id    INTEGER PRIMARY KEY REFERENCES quiz_students (id) ON DELETE CASCADE,
    password_hash TEXT NOT NULL,
    created_at    TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
