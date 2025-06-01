package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.Classes;
import com.eva.akademikev.types.dtos.output.ClassWithTeacherOutput;
import com.eva.akademikev.types.dtos.output.TeacherClassOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ClassesDao extends JpaRepository<Classes, Integer> {

    @Query("from Classes where id = :id")
    Classes getById(int id);
    @Query("From Classes c WHERE c.className = :className AND c.user.id = :teacherId ")
    Classes control(String className, UUID teacherId);

    @Query("SELECT new com.eva.akademikev.types.dtos.output.TeacherClassOutput(" +
            "c.id, c.className, c.subExam.name, " +
            "(SELECT tl.lessonExam.lesson.name FROM TeacherLesson tl WHERE tl.userTeacher = c.user ORDER BY tl.id LIMIT 1), " +
            "c.classType," +
            "(SELECT COUNT(s.id) FROM Subscription s WHERE s.classes.id = c.id), " +
            "0.0," +
            "0.0," +
            "0.0," +
            "null) " +
            "FROM Classes c " +
            "WHERE c.user.id = :teacherId AND c.newSubscriptions = true "+
            "AND NOT EXISTS (" +
            "SELECT 1 FROM StudentTeacher st " +
            "JOIN st.subscription s " +
            "WHERE st.userStudent.id = :studentId " +
            "AND st.userTeacher.id = :teacherId " +
            "AND s.classes.id = c.id " +
            "AND s.status = true)")
    List<TeacherClassOutput> getTeacherClasses(UUID teacherId,UUID studentId);
    @Query("SELECT DISTINCT new com.eva.akademikev.types.dtos.output.TeacherClassOutput(" +
            "c.id, " +
            "c.className, " +
            "c.subExam.name, " +
            "l.name, " +
            "c.classType, " +
            "(SELECT COUNT(s.id) FROM Subscription s WHERE s.classes.id = c.id)," +
            "0.0," +
            "0.0," +
            "0.0," +
            "null) " +
            "FROM Classes c " +
            "JOIN c.user u " +
            "JOIN TeacherLesson tl ON tl.userTeacher = u " +
            "JOIN tl.lessonExam le " +
            "JOIN le.lesson l " +
            "WHERE c.user.id = :teacherId " +
            "AND (SELECT MAX(tct.date) FROM TeacherClassTimes tct WHERE tct.classes = c) >= :twoDayAgo")
    List<TeacherClassOutput> getTeacherAllClasses(UUID teacherId, LocalDateTime twoDayAgo);

    @Query("SELECT new com.eva.akademikev.types.dtos.output.ClassWithTeacherOutput(" +
            "c.id, c.className, c.classType, c.quota, " +
            "COUNT(DISTINCT st.userStudent.id), " +
            "(c.quota - COUNT(DISTINCT st.userStudent.id)), " +
            "c.subExam.name, " +
            "0.0, " +
            "c.user.id, " +
            "CONCAT(c.user.firstName, ' ', c.user.lastName), " +
            "c.user.email, " +
            "c.user.identityNumber) " +
            "FROM Classes c " +
            "LEFT JOIN c.subscriptions s " +
            "LEFT JOIN s.studentTeachers st " +
            "LEFT JOIN c.teacherClassTimes tct " +
            "WHERE c.paymentReport = false " +
            "GROUP BY c.id, c.className, c.classType, c.quota, c.subExam.name, " +
            "c.user.id, c.user.firstName, c.user.lastName, c.user.email, c.user.identityNumber, " +
            "(SELECT MAX(t.date) FROM TeacherClassTimes t WHERE t.classes = c) " +
            "ORDER BY c.user.id, c.createdAt DESC")
    List<ClassWithTeacherOutput> findAllClassesWithTeacherInfo();

    @Query("SELECT DISTINCT c FROM Classes c JOIN c.teacherClassTimes tct " +
            "WHERE c.user.id = :teacherId " +
            "AND EXISTS (SELECT 1 FROM TeacherClassTimes t WHERE t.classes = c AND t.date >= :thresholdDate) " +
            "ORDER BY c.id")
    List<Classes> findTeacherClassesWithRecentLessons(UUID teacherId, LocalDateTime thresholdDate);

    @Query("from Classes where id != :id and className = :name and user.id = :teacherId")
    List<Classes> findAllByIdAndClassNameAndUserId(int id, String name,UUID teacherId);
}
