package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.enums.Roles;
import com.eva.akademikev.types.dtos.output.*;
import com.eva.akademikev.types.response.StudentInformationResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserDao extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE LOWER(u.nickName) = LOWER(:nickName)")
    boolean existsByNickNameIgnoreCase(String nickName);

    boolean existsByPhoneNumber(String phone);

    @Query("From User Where id = :userId")
    User getUserById(UUID userId);

    @Modifying
    @Query("UPDATE User SET visibleAccount = :visibleAccount Where role = :role AND id = :id")
    int updateTeacherAccountVisible(UUID id, boolean visibleAccount, Roles role);

    @Query("FROM User WHERE id = :id")
    User getRecommendExamId(UUID id);

    @Modifying
    @Query("UPDATE User SET recommendedExamId = :recommendedExamId WHERE id = :id")
    int updateRecommentExamId(UUID id, int recommendedExamId);

    @Query("SELECT new com.eva.akademikev.types.dtos.output.TeacherInformationOutput(" +
            "u.firstName, " +
            "u.lastName, " +
            "u.email, " +
            "u.phoneNumber, " +
            "u.visibleAccount, " +
            "COUNT(DISTINCT t.id), " +
            "COUNT(DISTINCT CASE WHEN s.status = true THEN st.id END), " +
            "COUNT(DISTINCT q.id), " +
            "u.nickName, " +
            "CAST(u.identityNumber AS string) , "  +
            "u.address )" +
            "FROM User u " +
            "LEFT JOIN u.teacherStudent st " +
            "LEFT JOIN st.subscription s " +
            "LEFT JOIN u.teacherLessons tl " +
            "LEFT JOIN tl.teacherLessonSubjects tls " +
            "LEFT JOIN tls.tests t " +
            "LEFT JOIN questions q ON t.id = q.test.id " +
            "WHERE u.id = :id AND u.role = 'TEACHER' " +
            "GROUP BY u.firstName, u.lastName, u.email, u.phoneNumber, u.visibleAccount,u.nickName,u.identityNumber,u.address")
    Optional<TeacherInformationOutput> getTeacherInformation(UUID id);

    @Query("from User u WHERE u.role = 'STUDENT'")
    List<User> getStudents();

    @Query("SELECT new com.eva.akademikev.types.dtos.output.GetTeacherOutput" +
            "(u.id, u.firstName, u.lastName, u.nickName, u.email, u.diploma, u.pictureUrl) "+
            "FROM User u WHERE u.superActivate = false AND role = TEACHER")
    List<GetTeacherOutput> getTeachers();

    @Query(value = "SELECT " +
            "CAST(u.id AS varchar) as teacherId, " +
            "u.nick_name as nickName, " +
            "u.picture_url as pictureUrl, " +
            "e.name as examName, " +
            "COUNT(DISTINCT t.id) as testCount, " +
            "COUNT(q.id) as questionCount, " +
            "bi.iban," +
            "u.phone_number," +
            "u.identity_number," +
            "u.email," +
            "u.first_name," +
            "u.last_name, " +
            "u.video_url "+
            "FROM users u " +
            "JOIN teacher_lessons tl ON tl.teacher_id = u.id " +
            "JOIN lesson_exam le ON tl.lesson_exam_id = le.id " +
            "JOIN sub_exams se ON le.sub_exam_id = se.id " +
            "JOIN exams e ON se.exam_id = e.id " +
            "LEFT JOIN teacher_lesson_subject tls ON tls.teacher_lesson_id = tl.id " +
            "LEFT JOIN test t ON t.teacher_lesson_subject_id = tls.id " +
            "LEFT JOIN questions q ON t.id = q.test_id " +
            "LEFT JOIN bank_information bi ON u.id = bi.users "+
            "WHERE u.super_activate = true " +
            "AND u.role = 'TEACHER' " +
            "GROUP BY u.id, u.nick_name, u.picture_url, e.name, bi.iban, u.phone_number,u.identity_number,u.email, u.first_name, u.last_name, u.video_url ",
            nativeQuery = true)
    List<TeacherProjectionOutput> getAllTeachers();

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.password = :password WHERE u.id = :id")
    void updatePassword(@Param("id") UUID id, @Param("password") String password);

    Optional<User> findByVerificationToken(String token);

    @Query(value = """
    SELECT 
        CAST(u.id AS varchar) as teacherId,
        u.nick_name as nickName, 
        u.picture_url as pictureUrl,
        STRING_AGG(DISTINCT e.name, ',') as examName,
        COUNT(DISTINCT CASE WHEN t.draft = false THEN t.id END) as testCount,
        COUNT(CASE WHEN t.draft = false THEN q.id END) as questionCount,
        -- Her öğretmen için DISTINCT ile ilk dersi alıyoruz
        (SELECT DISTINCT l.name 
         FROM lessons l 
         JOIN lesson_exam le ON le.lesson_id = l.id
         JOIN teacher_lessons tl2 ON tl2.lesson_exam_id = le.id
         WHERE tl2.teacher_id = u.id
         LIMIT 1) as lessonName,
         COUNT(DISTINCT st.id) as studentCount,
         COUNT(DISTINCT CASE WHEN c.new_subscriptions = true THEN c.id END) as classCount,
         u.video_url as videoUrl
    FROM users u 
    JOIN teacher_lessons tl ON tl.teacher_id = u.id 
    JOIN lesson_exam le ON tl.lesson_exam_id = le.id 
    JOIN lessons l ON le.lesson_id = l.id
    JOIN sub_exams se ON le.sub_exam_id = se.id 
    JOIN exams e ON se.exam_id = e.id
    LEFT JOIN teacher_lesson_subject tls ON tls.teacher_lesson_id = tl.id 
    LEFT JOIN test t ON t.teacher_lesson_subject_id = tls.id 
    LEFT JOIN questions q ON t.id = q.test_id 
    LEFT JOIN classes c ON u.id = c.teacher_id 
    LEFT JOIN student_teacher st ON u.id = st.teacher_id
    WHERE u.super_activate = true 
    AND u.visible_account = true 
    AND u.role = 'TEACHER' 
    AND (:nickName IS NULL OR CAST(u.nick_name AS TEXT) ILIKE '%' || CAST(:nickName AS TEXT) || '%')
    AND (:examId IS NULL OR e.id = :examId)
    AND (:lessonId IS NULL OR l.id = :lessonId)
    AND EXISTS (
        SELECT 1 
        FROM classes c 
        WHERE c.teacher_id = u.id 
        AND c.new_subscriptions = true
        AND NOT EXISTS (
                            SELECT 1
                            FROM student_teacher st
                            JOIN subscriptions s ON st.subscription_id = s.id
                            WHERE st.student_id = :studentId
                            AND st.teacher_id = u.id
                            AND s.class = c.id
                            AND s.status = true
                        )
    )
    GROUP BY u.id, u.nick_name, u.picture_url, u.video_url
    ORDER BY CAST(u.nick_name AS VARCHAR)
    LIMIT :size OFFSET :offset
    """, nativeQuery = true)
    List<TeacherProjectionOutput> searchTeachers(
            @Param("nickName") String nickName,
            @Param("examId") Integer examId,
            @Param("lessonId") Integer lessonId,
            @Param("studentId") UUID studentId,
            @Param("size") int size,
            @Param("offset") int offset
    );

    @Query(value = """
        SELECT COUNT(DISTINCT u.id)
        FROM users u
        WHERE u.visible_account = true
        AND u.role = 'TEACHER'
        AND (:nickName IS NULL OR CAST(u.nick_name AS TEXT) ILIKE '%' || CAST(:nickName AS TEXT) || '%')
        AND (:examId IS NULL OR EXISTS (
            SELECT 1 
            FROM classes c
            JOIN lesson_exam le ON le.id = c.sub_exam_id
            JOIN sub_exams se ON se.id = le.sub_exam_id
            JOIN exams e ON e.id = se.exam_id
            WHERE c.teacher_id = u.id 
            AND c.new_subscriptions = true
            AND e.id = :examId
        ))
        AND (:lessonId IS NULL OR EXISTS (
            SELECT 1 
            FROM classes c
            JOIN lesson_exam le ON le.id = c.sub_exam_id
            JOIN lessons l ON l.id = le.lesson_id
            WHERE c.teacher_id = u.id 
            AND c.new_subscriptions = true
            AND l.id = :lessonId
        ))
        AND EXISTS (
            SELECT 1 
            FROM classes c 
            WHERE c.teacher_id = u.id 
            AND c.new_subscriptions = true
        )
        """,
            nativeQuery = true)
    Long getTotalTeacherCount(
            @Param("nickName") String nickName,
            @Param("examId") Integer examId,
            @Param("lessonId") Integer lessonId
    );

    @Query("from User where id != :id AND email = :email")
    User controlEmail(UUID id, String email);

    @Query("from User where id != :id AND nickName = :nickName")
    User controlNickname(UUID id, String nickName);

    @Modifying
    @Query("update User set firstName = :firstName, lastName = :lastName, email = :email, address = :address, nickName = :nickName where id = :id")
    int updateTeacher(UUID id, String firstName, String lastName, String email, String address, String nickName);

    @Modifying
    @Query("update User set firstName = :firstName, lastName = :lastName, email = :email, address = :address  where id = :id")
    int updateStudent(UUID id, String firstName, String lastName, String email, String address);

    @Query("select new com.eva.akademikev.types.response.StudentInformationResponse(firstName, lastName,email,phoneNumber,address) from User where id = :id")
    StudentInformationResponse studentInformation(UUID id);

    @Query(value = """
                SELECT 
                    u.first_name AS firstName,
                    SUBSTRING(u.last_name, 1, 1) || '.' AS lastName,
                    STRING_AGG(DISTINCT se.name, ' - ') AS subExams,
                    l.name AS lessonName,
                    u.picture_url AS pictureUrl
                FROM 
                    users u
                JOIN 
                    teacher_lessons tl ON u.id = tl.teacher_id
                JOIN 
                    lesson_exam le ON tl.lesson_exam_id = le.id
                JOIN 
                    sub_exams se ON le.sub_exam_id = se.id
                JOIN 
                    lessons l ON le.lesson_id = l.id
                WHERE 
                    u.role = 'TEACHER' AND u.super_activate = true
                GROUP BY 
                    u.id, u.first_name, u.last_name, l.name, u.picture_url
            """, nativeQuery = true)
    List<Object[]> findByTeachers();
    @Modifying
    @Query("update User set phoneNumber = :phoneNumber where id = :currentUserId")
    void updatePhone(UUID currentUserId, String phoneNumber);
    @Modifying
    @Query("update User set identityNumber = :identityId where id = :currentUserId")
    void updateIdentityNumber(UUID currentUserId, Long identityId);
}
