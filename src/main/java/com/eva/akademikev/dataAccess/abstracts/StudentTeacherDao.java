package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentTeacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface StudentTeacherDao extends JpaRepository<StudentTeacher, Integer> {
    @Query("FROM StudentTeacher WHERE userTeacher.id = :teacherId AND userStudent.id = :studentId AND userTeacher.id != :studentId AND subscription.classes.id = :classId")
    StudentTeacher control(UUID studentId, UUID teacherId, int classId);

    @Query("FROM StudentTeacher WHERE userTeacher.id = :teacherId AND userStudent.id = :studentId AND userTeacher.id != :studentId")
    List<StudentTeacher> findByStudentAndTeacher(UUID studentId, UUID teacherId);

    @Query("""
                SELECT NEW map(
                    ut.nickName as nickName,
                    ut.id as teacherId,
                    e.name as examName,
                    t.id as testId,
                    t.title as title,
                    t.draft as draft,
                    SIZE(t.questions) as questionCount,
                    tls.name as subject
                )
                FROM StudentTeacher st
                JOIN st.userTeacher ut
                JOIN TeacherLesson tl ON tl.userTeacher = ut
                JOIN tl.lessonExam le
                JOIN le.subExam se
                JOIN se.exam e
                JOIN TeacherLessonSubject tls ON tls.teacherLesson = tl
                LEFT JOIN Test t ON t.teacherLessonSubjectId = tls
                WHERE st.userStudent.id = :id
                ORDER BY ut.nickName, e.name
            """)
    List<Map<String, Object>> getTeacherTestsByStudentId(@Param("id") UUID id);

    @Query("SELECT st.id, st.userTeacher.id, st.userTeacher.nickName, " +
            "st.subscription.id, st.subscription.subscriptionType.name, " +
            "st.subscription.subscriptionType.description, " +
            "st.subscription.startDate , " +
            "st.subscription.endDate, " +
            "st.userTeacher.pictureUrl," +
            "st.subscription.classes.className " +
            "FROM StudentTeacher st WHERE st.userStudent.id = :id AND st.subscription.status = true")
    List<Object[]> getAllSubscriptions(UUID id);

    List<StudentTeacher> findBySubscriptionClassesIdAndSubscriptionStatus(int id, boolean b);

    StudentTeacher findBySubscriptionId(int id);
    List<StudentTeacher> findByUserTeacherId(UUID teacherId);
    List<StudentTeacher> findAllByUserStudentId(UUID studentId);
    @Query("SELECT DATE(st.createdAt), COUNT(st.id) FROM StudentTeacher st GROUP BY DATE(st.createdAt) ORDER BY DATE(st.createdAt) DESC")
    List<Object[]> countTotalSubscriptionsByDay();

    Optional<StudentTeacher> findByUserStudentIdAndSubscriptionClassesId(UUID studentId, Integer classId);

    List<StudentTeacher> findAllByUserStudentIdAndSubscriptionStatus(UUID id, boolean b);
    @Query("SELECT st FROM StudentTeacher st " +
            "JOIN FETCH st.subscription s " +
            "WHERE st.userStudent.id = :userId " +
            "AND s.status = true " +
            "AND s.startDate <= CURRENT_TIMESTAMP " +
            "AND s.endDate >= CURRENT_TIMESTAMP " +
            "AND st.createdAt IN (" +
            "  SELECT MAX(st2.createdAt) FROM StudentTeacher st2 " +
            "  JOIN st2.subscription s2 " +
            "  WHERE st2.userStudent.id = :userId " +
            "  AND s2.status = true " +
            "  AND s2.startDate <= CURRENT_TIMESTAMP " +
            "  AND s2.endDate >= CURRENT_TIMESTAMP " +
            "  GROUP BY st2.userTeacher.id" +
            ")")
    List<StudentTeacher> findLatestActiveSubscriptionsPerTeacher(@Param("userId") UUID userId);

}
