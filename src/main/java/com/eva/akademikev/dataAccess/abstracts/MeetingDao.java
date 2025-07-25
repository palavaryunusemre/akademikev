package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.Meeting;
import com.eva.akademikev.types.dtos.output.GetMeetingOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public interface MeetingDao extends JpaRepository<Meeting,Long> {
    @Query("SELECT new com.eva.akademikev.types.dtos.output.GetMeetingOutput(" +
            "m.id, m.meetingName, m.teacherClassTimes.id, m.educationPackageLessonTime.id, " +
            "m.teacher.id, CONCAT(m.teacher.firstName, ' ', m.teacher.lastName), m.startTime) " +
            "FROM Meeting m " +
            "WHERE m.teacher.id = :id AND m.isActive = true")
    List<GetMeetingOutput> findByIsActiveTrueAndTeacher(UUID id);
    /*
    @Query("SELECT new com.eva.akademikev.types.dtos.output.GetMeetingOutput(" +
            "m.id, m.meetingName, m.teacherClassTimes.id, m.educationPackageLessonTime.id) " +
            "FROM Meeting m " +
            "JOIN m.teacher t " +
            "LEFT JOIN StudentTeacher st ON st.userTeacher = t " +
            "LEFT JOIN st.subscription sub " +
            "LEFT JOIN EducationPackageSubscription eps ON eps.users.id = :studentId " +
            "WHERE st.userStudent.id = :studentId " +
            "AND st.userTeacher.id = :teacherId " +
            "AND m.isActive = true " +
            "AND (" +
            "(m.teacherClassTimes IS NOT NULL " +
            "AND sub.classes.id = m.teacherClassTimes.classes.id " +
            "AND sub.status = true) " +
            "OR (m.educationPackageLessonTime IS NOT NULL " +
            "AND eps.educationPackageClasses.id = m.educationPackageLessonTime.educationPackageClasses.id)" +
            ")")
    List<GetMeetingOutput> findActiveMeetingsByStudentId(UUID teacherId, UUID studentId);
     */
    Optional<Meeting> findByMeetingId(String meetingId);
    Optional<Meeting> findByTeacherClassTimesId(int classTimeId);

    List<Meeting> findAllByTeacherClassTimesClassesId(Integer classId);
    @Query(value = """
        SELECT 
            m.id,
            m.meeting_name,
            m.teacher_class_times,
            m.education_package_lesson_time,
            t.id as teacher_id,
            CONCAT(t.first_name, ' ', t.last_name) as teacher_name,
            m.start_time
        FROM meetings m 
        JOIN users t ON m.teacher_id = t.id
        WHERE m.is_active = true 
        AND (
            EXISTS (
                SELECT 1 
                FROM student_teacher st 
                JOIN subscriptions sub ON st.subscription_id = sub.id
                WHERE st.student_id = :studentId
                AND st.teacher_id = m.teacher_id 
                AND m.teacher_class_times IS NOT NULL 
                AND sub.class = (
                    SELECT tct.class_id 
                    FROM teacher_class_times tct 
                    WHERE tct.id = m.teacher_class_times
                )
                AND sub.status = true
            ) 
            OR 
            EXISTS (
                SELECT 1 
                FROM education_package_subscription eps 
                WHERE eps.student = :studentId
                AND m.education_package_lesson_time IS NOT NULL 
                AND eps.education_package_classes = (
                    SELECT eplt.education_package_classes 
                    FROM education_package_lesson_time eplt 
                    WHERE eplt.id = m.education_package_lesson_time
                )
            )
        )
        """, nativeQuery = true)
    List<Object[]> findAllActiveMeetingsByStudentIdWithSubscriptionCheck(UUID studentId);

    Optional<Meeting> findByEducationPackageLessonTimeId(Long educationPackageLessonTimeId);
}
