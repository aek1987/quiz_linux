package dz.quiz.quiz;

import lombok.Getter;

import java.util.List;

public final class QuizModels {
    private QuizModels() {
    }

    public static class Course {
        private Long id;
        private String title, description, category;
        private Integer published, questionCount, attemptCount;

        public Course() {
        }

        public Course(Long id, String title, String description, String category, Integer published, Integer questionCount, Integer attemptCount) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.category = category;
            this.published = published;
            this.questionCount = questionCount;
            this.attemptCount = attemptCount;
        }

        public Long id() {
            return id;
        }

        public String title() {
            return title;
        }

        public String description() {
            return description;
        }

        public String category() {
            return category;
        }

        public Integer published() {
            return published;
        }

        public Integer questionCount() {
            return questionCount;
        }

        public Integer attemptCount() {
            return attemptCount;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long v) {
            id = v;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String v) {
            title = v;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String v) {
            description = v;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String v) {
            category = v;
        }

        public Integer getPublished() {
            return published;
        }

        public void setPublished(Integer v) {
            published = v;
        }

        public Integer getQuestionCount() {
            return questionCount;
        }

        public void setQuestionCount(Integer v) {
            questionCount = v;
        }

        public Integer getAttemptCount() {
            return attemptCount;
        }

        public void setAttemptCount(Integer v) {
            attemptCount = v;
        }
    }

    public static class Answer {
        private Long id;
        private String text;
        private Boolean correct;

        public Answer() {
        }

        public Answer(Long id, String text, Boolean correct) {
            this.id = id;
            this.text = text;
            this.correct = correct;
        }

        public Long id() {
            return id;
        }

        public String text() {
            return text;
        }

        public Boolean correct() {
            return correct;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long v) {
            id = v;
        }

        public String getText() {
            return text;
        }

        public void setText(String v) {
            text = v;
        }

        public Boolean getCorrect() {
            return correct;
        }

        public void setCorrect(Boolean v) {
            correct = v;
        }
    }

    @Getter
    public static class Question {
        private Long id, courseId;
        private String courseTitle;
        private String difficulty;
        private String prompt;

        public void setPromptTranslations(String promptTranslations) {
            this.promptTranslations = promptTranslations;
        }

        private String promptTranslations;
        private String explanation;
        private Integer partNo;
        private List<Answer> answers;

        public Question() {
        }

        public Question(Long id, Long courseId, String courseTitle, String difficulty, String prompt, String explanation, List<Answer> answers) {
            this.id = id;
            this.courseId = courseId;
            this.courseTitle = courseTitle;
            this.difficulty = difficulty;
            this.prompt = prompt;
            this.explanation = explanation;
            this.answers = answers;
        }

        public Long id() {
            return id;
        }

        public Long courseId() {
            return courseId;
        }

        public String courseTitle() {
            return courseTitle;
        }

        public String difficulty() {
            return difficulty;
        }

        public String prompt() {
            return prompt;
        }

        public String explanation() {
            return explanation;
        }

        public Integer partNo() {
            return partNo;
        }

        public List<Answer> answers() {
            return answers;
        }

        public void setId(Long v) {
            id = v;
        }

        public void setCourseId(Long v) {
            courseId = v;
        }

        public void setCourseTitle(String v) {
            courseTitle = v;
        }

        public void setDifficulty(String v) {
            difficulty = v;
        }

        public void setPrompt(String v) {
            prompt = v;
        }

        public void setExplanation(String v) {
            explanation = v;
        }

        public void setPartNo(Integer v) {
            partNo = v;
        }

        public void setAnswers(List<Answer> v) {
            answers = v;
        }
    }

    public static class Student {
        private Long id;
        private String login, displayName, email, level, status, role;
        private Integer attemptCount, averageScore;

        public Student() {
        }

        public Student(Long id, String login, String displayName, String email, String level, String status, String role, Integer attemptCount, Integer averageScore) {
            this.id = id;
            this.login = login;
            this.displayName = displayName;
            this.email = email;
            this.level = level;
            this.status = status;
            this.role = role;
            this.attemptCount = attemptCount;
            this.averageScore = averageScore;
        }

        public Long id() {
            return id;
        }

        public String login() {
            return login;
        }

        public String displayName() {
            return displayName;
        }

        public String email() {
            return email;
        }

        public String level() {
            return level;
        }

        public String status() {
            return status;
        }

        public String role() {
            return role;
        }

        public Integer attemptCount() {
            return attemptCount;
        }

        public Integer averageScore() {
            return averageScore;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long v) {
            id = v;
        }

        public String getLogin() {
            return login;
        }

        public void setLogin(String v) {
            login = v;
        }

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String v) {
            displayName = v;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String v) {
            email = v;
        }

        public String getLevel() {
            return level;
        }

        public void setLevel(String v) {
            level = v;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String v) {
            status = v;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String v) {
            role = v;
        }

        public Integer getAttemptCount() {
            return attemptCount;
        }

        public void setAttemptCount(Integer v) {
            attemptCount = v;
        }

        public Integer getAverageScore() {
            return averageScore;
        }

        public void setAverageScore(Integer v) {
            averageScore = v;
        }
    }

    public static class Attempt {
        private Long id, courseId, labId, studentId;
        private String courseTitle, labTitle, studentName, difficulty, startedAt, completedAt;
        private Integer score, total, partNo;
        private Long durationMs;

        public Attempt() {
        }

        public Attempt(Long id, Long courseId, String courseTitle, Long studentId, String studentName, String difficulty, Integer score, Integer total, String startedAt, String completedAt) {
            this.id = id;
            this.courseId = courseId;
            this.courseTitle = courseTitle;
            this.studentId = studentId;
            this.studentName = studentName;
            this.difficulty = difficulty;
            this.score = score;
            this.total = total;
            this.startedAt = startedAt;
            this.completedAt = completedAt;
        }

        public Long id() {
            return id;
        }

        public Long courseId() {
            return courseId;
        }

        public Long labId() {
            return labId;
        }

        public String courseTitle() {
            return courseTitle;
        }

        public String labTitle() {
            return labTitle;
        }

        public Long studentId() {
            return studentId;
        }

        public String studentName() {
            return studentName;
        }

        public String difficulty() {
            return difficulty;
        }

        public Integer score() {
            return score;
        }

        public Integer total() {
            return total;
        }

        public Integer partNo() {
            return partNo;
        }

        public String startedAt() {
            return startedAt;
        }

        public String completedAt() {
            return completedAt;
        }

        public Long durationMs() {
            return durationMs;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long v) {
            id = v;
        }

        public Long getCourseId() {
            return courseId;
        }

        public void setCourseId(Long v) {
            courseId = v;
        }

        public Long getLabId() {
            return labId;
        }

        public void setLabId(Long v) {
            labId = v;
        }

        public String getCourseTitle() {
            return courseTitle;
        }

        public void setCourseTitle(String v) {
            courseTitle = v;
        }

        public String getLabTitle() {
            return labTitle;
        }

        public void setLabTitle(String v) {
            labTitle = v;
        }

        public Long getStudentId() {
            return studentId;
        }

        public void setStudentId(Long v) {
            studentId = v;
        }

        public String getStudentName() {
            return studentName;
        }

        public void setStudentName(String v) {
            studentName = v;
        }

        public String getDifficulty() {
            return difficulty;
        }

        public void setDifficulty(String v) {
            difficulty = v;
        }

        public Integer getScore() {
            return score;
        }

        public void setScore(Integer v) {
            score = v;
        }

        public Integer getPartNo() {
            return partNo;
        }

        public void setPartNo(Integer v) {
            partNo = v;
        }

        public Integer getTotal() {
            return total;
        }

        public void setTotal(Integer v) {
            total = v;
        }

        public String getStartedAt() {
            return startedAt;
        }

        public void setStartedAt(String v) {
            startedAt = v;
        }

        public String getCompletedAt() {
            return completedAt;
        }

        public void setCompletedAt(String v) {
            completedAt = v;
        }

        public Long getDurationMs() {
            return durationMs;
        }

        public void setDurationMs(Long v) {
            durationMs = v;
        }
    }

    public static class Note {
        private Long id, courseId;
        private String courseTitle, body, updatedAt;

        public Note() {
        }

        public Note(Long id, Long courseId, String courseTitle, String body, String updatedAt) {
            this.id = id;
            this.courseId = courseId;
            this.courseTitle = courseTitle;
            this.body = body;
            this.updatedAt = updatedAt;
        }

        public Long id() {
            return id;
        }

        public Long courseId() {
            return courseId;
        }

        public String courseTitle() {
            return courseTitle;
        }

        public String body() {
            return body;
        }

        public String updatedAt() {
            return updatedAt;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long v) {
            id = v;
        }

        public Long getCourseId() {
            return courseId;
        }

        public void setCourseId(Long v) {
            courseId = v;
        }

        public String getCourseTitle() {
            return courseTitle;
        }

        public void setCourseTitle(String v) {
            courseTitle = v;
        }

        public String getBody() {
            return body;
        }

        public void setBody(String v) {
            body = v;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String v) {
            updatedAt = v;
        }
    }

    public record AnswerInput(Long questionId, Long answerId) {
    }

    public record SubmitAttempt(Long attemptId, String level, Integer partNo, List<AnswerInput> answers) {
        public SubmitAttempt(String level, Integer partNo, List<AnswerInput> answers) {
            this(null, level, partNo, answers);
        }
    }

    public record StartAttempt(String level, Integer partNo) {
    }

    public static class PartProgress {
        private Integer partNo, total, solved, activated;
        private String title;

        public PartProgress() {
        }

        public Integer getPartNo() {
            return partNo;
        }

        public void setPartNo(Integer v) {
            partNo = v;
        }

        public Integer getTotal() {
            return total;
        }

        public void setTotal(Integer v) {
            total = v;
        }

        public Integer getSolved() {
            return solved;
        }

        public void setSolved(Integer v) {
            solved = v;
        }

        public Integer getActivated() {
            return activated;
        }

        public void setActivated(Integer v) {
            activated = v;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String v) {
            title = v;
        }

        public Integer partNo() {
            return partNo;
        }

        public Integer total() {
            return total;
        }

        public Integer solved() {
            return solved;
        }

        public Integer activated() {
            return activated;
        }

        public String title() {
            return title;
        }
    }

    public static class CourseLab {
        private Long id;
        private Integer labNo, activated, questionCount;
        private String title;

        public CourseLab() {
        }

        public Long getId() {
            return id;
        }

        public void setId(Long v) {
            id = v;
        }

        public Integer getLabNo() {
            return labNo;
        }

        public void setLabNo(Integer v) {
            labNo = v;
        }

        public Integer getActivated() {
            return activated;
        }

        public void setActivated(Integer v) {
            activated = v;
        }

        public Integer getQuestionCount() {
            return questionCount;
        }

        public void setQuestionCount(Integer v) {
            questionCount = v;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String v) {
            title = v;
        }

        public Long id() {
            return id;
        }

        public Integer labNo() {
            return labNo;
        }

        public Integer activated() {
            return activated;
        }

        public Integer questionCount() {
            return questionCount;
        }

        public String title() {
            return title;
        }
    }

    public static class LeaderboardEntry {
        private Integer rank, score, total;
        private Long studentId, durationMs;
        private String displayName, medal, login;

        public LeaderboardEntry() {
        }

        public Integer getRank() {
            return rank;
        }

        public void setRank(Integer v) {
            rank = v;
        }

        public Integer getScore() {
            return score;
        }

        public void setScore(Integer v) {
            score = v;
        }

        public Integer getTotal() {
            return total;
        }

        public void setTotal(Integer v) {
            total = v;
        }

        public Long getStudentId() {
            return studentId;
        }

        public void setStudentId(Long v) {
            studentId = v;
        }

        public Long getDurationMs() {
            return durationMs;
        }

        public void setDurationMs(Long v) {
            durationMs = v;
        }

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String v) {
            displayName = v;
        }

        public String getMedal() {
            return medal;
        }

        public void setMedal(String v) {
            medal = v;
        }

        public Integer rank() {
            return rank;
        }

        public Integer score() {
            return score;
        }

        public Integer total() {
            return total;
        }

        public Long studentId() {
            return studentId;
        }

        public Long durationMs() {
            return durationMs;
        }

        public String displayName() {
            return displayName;
        }

        public String getLogin() {
            return login;
        }

        public void setLogin(String v) {
            login = v;
        }

        public String login() {
            return login;
        }

        public String medal() {
            return medal;
        }
    }

    public record QuestionFeedback(Long questionId, String prompt, boolean correct, String explanation,
                                   String correctAnswer) {
    }

    public record QuizResult(int score, int total, List<QuestionFeedback> details) {
    }

    public record CourseInput(String title, String description, String category, Integer published) {
    }

    public record QuestionInput(Long courseId, Integer labNo, String difficulty, String prompt, String explanation,
                                List<AnswerOption> answers) {
        public QuestionInput(Long courseId, String difficulty, String prompt, String explanation, List<AnswerOption> answers) {
            this(courseId, 1, difficulty, prompt, explanation, answers);
        }
    }

    public record AnswerOption(String text, Boolean correct) {
    }

    public record StudentInput(String login, String displayName, String email, String level, String status,
                               String role) {
    }

    public record NoteInput(Long courseId, String body) {
    }

    public record StudentRegistration(String displayName, String email, String level, String password) {
    }

    public record StudentLogin(String username, String password) {
    }

    public record StudentPasswordReset(String password) {
    }

    public record QuizSummary(String displayName, String level, Integer courses, Integer attempts, Integer averageScore,
                              List<Course> recentCourses, List<Attempt> recentAttempts) {
    }
}
