package dz.quiz.quiz;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;
import static dz.quiz.quiz.QuizModels.*;

@Mapper
public interface QuizMapper {
    List<Course> courses(@Param("admin") boolean admin);
    Course course(@Param("id") long id);
    int insertCourse(CourseInput input);

    Long lastCourseId();
    int updateCourse(@Param("id") long id, @Param("input") CourseInput input);
    int deleteCourse(@Param("id") long id);
    List<Question> questions(@Param("courseId") Long courseId, @Param("difficulty") String difficulty, @Param("includeAnswers") boolean includeAnswers);
    List<Question> studentQuestions(@Param("courseId") long courseId, @Param("difficulty") String difficulty, @Param("partNo") int partNo, @Param("studentId") long studentId);
    List<PartProgress> partProgress(@Param("courseId") long courseId, @Param("difficulty") String difficulty, @Param("studentId") long studentId);

    List<CourseLab> labs(@Param("courseId") long courseId);

    CourseLab lab(@Param("courseId") long courseId, @Param("labNo") int labNo);

    int insertLab(@Param("courseId") long courseId, @Param("title") String title);

    int setLabActivated(@Param("courseId") long courseId, @Param("labNo") int labNo, @Param("activated") boolean activated);
    List<Answer> answers(@Param("questionId") long questionId);

    int insertQuestion(@Param("input") QuestionInput input, @Param("labId") long labId);
    Long lastQuestionId();
    int insertAnswer(@Param("questionId") long questionId, @Param("text") String text, @Param("correct") boolean correct, @Param("position") int position);

    int updateQuestion(@Param("id") long id, @Param("input") QuestionInput input, @Param("labId") long labId);
    int deleteAnswers(@Param("questionId") long questionId);
    int deleteQuestion(@Param("id") long id);
    int insertStudent(@Param("login") String login, @Param("name") String name, @Param("email") String email);
    int insertStudentAccount(@Param("login") String login, @Param("name") String name, @Param("email") String email, @Param("level") String level);
    int saveStudentPassword(@Param("studentId") long studentId, @Param("passwordHash") String passwordHash);
    int updateStudentPassword(@Param("studentId") long studentId, @Param("passwordHash") String passwordHash);
    String studentPasswordHash(@Param("login") String login);
    Student studentByLogin(@Param("login") String login);
    Student findStudentByLogin(@Param("login") String login);
    Student findStudentByLoginIgnoreCaseExcludingId(@Param("login") String login, @Param("id") long id);
    Student studentById(@Param("id") long id);
    int updateStudentProfile(@Param("id") long id, @Param("login") String login, @Param("name") String name, @Param("email") String email, @Param("level") String level);
    int updateStudentProfile0(@Param("id") long id, @Param("name") String name, @Param("email") String email, @Param("level") String level);
    int updateStudentAdmin(@Param("id") long id, @Param("input") StudentInput input);
    List<Student> students();

    int insertAttempt(@Param("studentId") long studentId, @Param("courseId") long courseId, @Param("difficulty") String difficulty, @Param("partNo") int partNo, @Param("labId") long labId, @Param("total") int total);
    Long lastAttemptId();

    Attempt pendingAttempt(@Param("id") long id, @Param("studentId") long studentId, @Param("courseId") long courseId);
    int correctAnswer(@Param("questionId") long questionId, @Param("answerId") long answerId);
    int answerBelongsToQuestion(@Param("questionId") long questionId, @Param("answerId") long answerId);
    int markStudentAdmin(@Param("id") long id);
    int insertResult(@Param("attemptId") long attemptId, @Param("questionId") long questionId, @Param("answerId") Long answerId, @Param("correct") boolean correct);
    int finishAttempt(@Param("id") long id, @Param("score") int score);
    List<Attempt> attempts(@Param("studentId") Long studentId, @Param("courseId") Long courseId, @Param("labId") Long labId, @Param("sortBest") boolean sortBest);

    List<LeaderboardEntry> leaderboard(@Param("courseId") long courseId, @Param("labId") long labId, @Param("difficulty") String difficulty);

    List<LeaderboardEntry> simulationLeaderboard(@Param("courseId") long courseId, @Param("labId") long labId, @Param("difficulty") String difficulty, @Param("loginPrefix") String loginPrefix, @Param("emailPrefix") String emailPrefix);

    int insertSimulationRun(@Param("runId") String runId, @Param("courseId") long courseId, @Param("labId") long labId, @Param("labNo") int labNo, @Param("difficulty") String difficulty);

    Map<String, Object> simulationRun(@Param("runId") String runId);

    int deleteSimulationRun(@Param("runId") String runId);

    int finishSimulationAttempt(@Param("id") long id, @Param("score") int score, @Param("durationMs") long durationMs);

    int deleteSimulationResults(@Param("loginPrefix") String loginPrefix, @Param("emailPrefix") String emailPrefix);

    int deleteSimulationAttempts(@Param("loginPrefix") String loginPrefix, @Param("emailPrefix") String emailPrefix);

    int deleteSimulationNotes(@Param("loginPrefix") String loginPrefix, @Param("emailPrefix") String emailPrefix);

    int deleteSimulationCredentials(@Param("loginPrefix") String loginPrefix, @Param("emailPrefix") String emailPrefix);

    int deleteSimulationStudents(@Param("loginPrefix") String loginPrefix, @Param("emailPrefix") String emailPrefix);
    int averageScore(@Param("studentId") long studentId);
    int attemptCount(@Param("studentId") long studentId);
    List<Note> notes(@Param("studentId") long studentId);
    int insertNote(@Param("studentId") long studentId, @Param("input") NoteInput input);
    int updateNote(@Param("id") long id, @Param("studentId") long studentId, @Param("input") NoteInput input);
    int deleteNote(@Param("id") long id, @Param("studentId") long studentId);
}
