package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface StudentTestDao extends JpaRepository<StudentTest, Integer> {

    @Query("SELECT DISTINCT test.id " +
            "FROM StudentTest " +
            "WHERE userStudent.id = :studentId")
    List<Integer> getStudentTest(UUID studentId);
    @Query("SELECT DISTINCT new map(" +
            "t.id as testId, " +
            "t.title as title, " +
            "t.description as description, " +
            "tls.name as subject, " +
            "u.nickName as nickName, " +
            "u.id as teacherId, " +
            "tls.id as subjectId, " +
            "COUNT(DISTINCT q.id) as totalQuestions, " +
            "COUNT(DISTINCT sq.id) as answeredQuestions) " +
            "FROM StudentTest st " +
            "JOIN st.test t " +
            "JOIN t.teacherLessonSubjectId tls " +
            "JOIN tls.teacherLesson.userTeacher u " +
            "JOIN t.questions q " +
            "LEFT JOIN st.studentQuestions sq " +
            "WHERE st.userStudent.id = :studentId " +
            "GROUP BY t.id, t.title, t.description, tls.name, u.nickName, u.id, tls.id")
    List<Map<String, Object>> findTestSummary(@Param("studentId") UUID studentId);

    @Query("SELECT q.id as questionId, " +
            "q.index as questionIndex, " +
            "q.correctOption as correctOption, " +
            "sq.answer as studentAnswer " +
            "FROM StudentTest st " +
            "JOIN st.test t " +
            "JOIN t.questions q " +
            "LEFT JOIN st.studentQuestions sq ON sq.question.id = q.id " +
            "WHERE st.userStudent.id = :studentId AND t.id = :testId")
    List<Map<String, Object>> findTestQuestionDetails(@Param("studentId") UUID studentId, @Param("testId") int testId);

    @Query("FROM StudentTest st WHERE st.test.id = :testId AND st.userStudent.id = :studentId")
    StudentTest findByStudentAndTest(UUID studentId, int testId);

    Optional<StudentTest> findByTestId(int id);
    @Modifying
    void deleteAllByTestId(int id);

    List<StudentTest> findAllByTestId(int id);
}
