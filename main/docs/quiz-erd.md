# LearnSpace quiz database ERD

The diagram shows the SQLite entities used by student accounts, course labs, questions, attempts, results, and notes.
Lab access is controlled by `quiz_labs.activated`; rank and medals are calculated from completed attempts and are not
stored as separate records.

```mermaid
erDiagram
    QUIZ_STUDENTS {
        INTEGER id PK
        TEXT login UK
        TEXT display_name
        TEXT email
        TEXT level
        TEXT status
        TEXT role
        TEXT created_at
    }

    QUIZ_ACCOUNT_CREDENTIALS {
        INTEGER student_id PK, FK
        TEXT password_hash
        TEXT created_at
    }

    QUIZ_COURSES {
        INTEGER id PK
        TEXT title
        TEXT description
        TEXT category
        INTEGER published
        TEXT created_at
        TEXT updated_at
    }

    QUIZ_LABS {
        INTEGER id PK
        INTEGER course_id FK
        INTEGER lab_no
        TEXT title
        INTEGER activated
        TEXT created_at
    }

    QUIZ_QUESTIONS {
        INTEGER id PK
        INTEGER course_id FK
        INTEGER lab_id FK
        INTEGER part_no
        TEXT difficulty
        TEXT prompt
        TEXT explanation
        TEXT created_at
    }

    QUIZ_ANSWERS {
        INTEGER id PK
        INTEGER question_id FK
        TEXT answer_text
        INTEGER is_correct
        INTEGER position
    }

    QUIZ_ATTEMPTS {
        INTEGER id PK
        INTEGER student_id FK
        INTEGER course_id FK
        INTEGER lab_id FK
        TEXT difficulty
        INTEGER part_no
        INTEGER score
        INTEGER total
        INTEGER duration_ms
        TEXT started_at
        TEXT completed_at
    }

    QUIZ_RESULTS {
        INTEGER id PK
        INTEGER attempt_id FK
        INTEGER question_id FK
        INTEGER answer_id FK
        INTEGER correct
    }

    QUIZ_NOTES {
        INTEGER id PK
        INTEGER student_id FK
        INTEGER course_id FK
        TEXT body
        TEXT created_at
        TEXT updated_at
    }

    QUIZ_STUDENTS ||--o| QUIZ_ACCOUNT_CREDENTIALS: authenticates
    QUIZ_COURSES ||--o{ QUIZ_LABS: contains
    QUIZ_COURSES ||--o{ QUIZ_QUESTIONS: organizes
    QUIZ_LABS ||--o{ QUIZ_QUESTIONS: groups
    QUIZ_QUESTIONS ||--|{ QUIZ_ANSWERS: offers
    QUIZ_STUDENTS ||--o{ QUIZ_ATTEMPTS: takes
    QUIZ_COURSES ||--o{ QUIZ_ATTEMPTS: assesses
    QUIZ_LABS ||--o{ QUIZ_ATTEMPTS: records
    QUIZ_ATTEMPTS ||--|{ QUIZ_RESULTS: contains
    QUIZ_QUESTIONS ||--o{ QUIZ_RESULTS: answered_in
    QUIZ_ANSWERS o|--o{ QUIZ_RESULTS: selected_as
    QUIZ_STUDENTS ||--o{ QUIZ_NOTES: writes
    QUIZ_COURSES o|--o{ QUIZ_NOTES: references
```

## Integrity rules

- Each lab number is unique within its course. Lab 1 remains active; administrators activate later labs.
- Each attempt belongs to one student, course, and lab. `duration_ms` records elapsed server time and supports speed
  tie-breaks.
- Each question has one or more answer choices. Each attempt can record at most one result per question.
- `quiz_results.answer_id` is nullable so an unanswered result can remain representable; submitted quiz answers are
  validated by the API.
- A student's credential row is optional for administrator-created profiles and required for student password sign-in.
