package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.TeacherClassTimes;
import com.eva.akademikev.types.dtos.output.MeetingNotificationOutput;
import com.eva.akademikev.types.dtos.output.TeacherClassOutput;
import com.eva.akademikev.types.dtos.output.TeacherClassTimeOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TeacherClassTimeDao extends JpaRepository<TeacherClassTimes, Integer> {

    TeacherClassTimes findById(int id);
    @Query(value = "SELECT tct.* FROM teacher_class_times tct " +
            "JOIN classes c ON tct.class_id = c.id " +
            "WHERE c.teacher_id = :teacherId " +
            "AND tct.id != :timeId " +
            "AND (" +
            "(tct.date <= :date AND tct.date + INTERVAL '1 hour' > :date) OR " +
            "(tct.date < :oneHourAfter AND tct.date + INTERVAL '1 hour' >= :oneHourAfter) OR " +
            "(tct.date >= :date AND tct.date < :oneHourAfter)" +
            ")", nativeQuery = true)
    List<TeacherClassTimes> control(UUID teacherId, LocalDateTime date, LocalDateTime oneHourAfter, int timeId);

    @Query("SELECT new com.eva.akademikev.types.dtos.output.TeacherClassTimeOutput(" +
            "tlt.id, tlt.date) " +
            "FROM TeacherClassTimes tlt " +
            "WHERE tlt.classes.id = :id")
    List<TeacherClassTimeOutput> teacherClassTimes(Integer id);

    @Query("SELECT tct FROM TeacherClassTimes tct " +
            "WHERE tct.classes.id IN (SELECT c.id FROM Classes c) " +
            "AND tct.classes.user.id = :teacherId " +
            "AND tct.date > :oneHoursAgo " +
            "ORDER BY tct.date")
    List<TeacherClassTimes> findTeacherClassTimesForCurrentWeek(UUID teacherId,LocalDateTime oneHoursAgo);
    @Query("""
    SELECT DISTINCT new com.eva.akademikev.types.dtos.output.MeetingNotificationOutput(
        tct.id,
        c.className,
        tct.date,
        t.email,
        t.firstName,
        t.id
    )
    FROM TeacherClassTimes tct
    JOIN tct.classes c
    JOIN c.user t
    WHERE tct.date <= :endTime AND tct.date > :startTime
    AND NOT EXISTS (
        SELECT 1 
        FROM MeetingNotification mn 
        WHERE mn.tctId = tct.id 
        AND mn.userId IN (t.id)
        AND mn.notificationSent = true
    )
""")
    List<MeetingNotificationOutput> findTeacherUpcomingClassTimesForNotification(LocalDateTime startTime, LocalDateTime endTime);

    @Query("""
    SELECT DISTINCT new com.eva.akademikev.types.dtos.output.MeetingNotificationOutput(
        tct.id,
        c.className,
        tct.date,
        s.email,
        s.firstName,
        s.id
    )
    FROM TeacherClassTimes tct
    JOIN tct.classes c
    JOIN c.subscriptions sub
    JOIN sub.studentTeachers st
    JOIN st.userStudent s
    WHERE tct.date <= :endTime AND tct.date > :startTime
    AND sub.status = true
    AND NOT EXISTS (
        SELECT 1 
        FROM MeetingNotification mn 
        WHERE mn.tctId = tct.id 
        AND mn.userId IN (s.id)
        AND mn.notificationSent = true
    )
""")
    List<MeetingNotificationOutput> findStudentUpcomingClassTimesForNotification(LocalDateTime startTime, LocalDateTime endTime);

    List<TeacherClassTimes> findAllByClassesId(int id);
    @Query("SELECT new com.eva.akademikev.types.dtos.output.TeacherClassOutput(" +
            "c.id, c.className, c.subExam.name, null, c.classType, " +
            "0L, 0.0, 0.0, 0.0, null) " +
            "FROM Classes c " +
            "WHERE c.user.id = :teacherId " +
            "AND EXISTS (" +
            "    SELECT 1 FROM TeacherClassTimes t " +
            "    LEFT JOIN t.meetings m " +
            "    WHERE t.classes = c " +
            "    AND t.date >= :thresholdDate " +
            "    AND (m IS NULL OR m.teacher.id != :teacherId " +
            "        OR CASE WHEN :isAdmin = true THEN true ELSE m.duration <= 20 END)" +
            ")" +
            "GROUP BY c.id, c.className, c.subExam.name, c.classType")
    List<TeacherClassOutput> teacherClassTimesUpdate(@Param("teacherId") UUID teacherId,
                                                     @Param("thresholdDate") LocalDateTime thresholdDate,
                                                     @Param("isAdmin") boolean isAdmin);

    @Query("SELECT new com.eva.akademikev.types.dtos.output.TeacherClassTimeOutput(t.id, t.date) " +
            "FROM TeacherClassTimes t " +
            "LEFT JOIN t.meetings m " +
            "WHERE t.classes.id = :classId " +
            "AND (m IS NULL " +
            "     OR CASE WHEN :isAdmin = true THEN true ELSE m.duration <= 20 END) " +
            "GROUP BY t.id, t.date")
    List<TeacherClassTimeOutput> findByClassTimesUpdate(@Param("classId") int classId,
                                                        @Param("isAdmin") boolean isAdmin);

    Optional<TeacherClassTimes> findTopByClassesIdOrderByDateDesc(int classId);

    @Query("SELECT tct FROM TeacherClassTimes tct WHERE tct.date = " + "(SELECT MAX(t.date) FROM TeacherClassTimes t WHERE t.classes = tct.classes) " + "AND tct.date < :thresholdDate")
    List<TeacherClassTimes> findClassesWithLastLessonMoreThan3DaysAgo(LocalDateTime thresholdDate);

    @Query("SELECT t FROM TeacherClassTimes t WHERE t.classes.id = :classId AND t.date >= :currentTimestamp ORDER BY t.date ASC")
    List<TeacherClassTimes> findByClassesId(@Param("classId") int classId, LocalDateTime currentTimestamp);

    Optional<TeacherClassTimes> findTopByClassesIdOrderByDateAsc(Integer classId);
}
