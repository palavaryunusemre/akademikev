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
    @Query("SELECT new com.eva.akademikev.types.dtos.output.GetMeetingOutput(m.id, m.meetingName, m.teacherClassTimes.id, m.educationPackageLessonTime.id) FROM Meeting m WHERE m.teacher.id = :id AND m.isActive = true")
    List<GetMeetingOutput> findByIsActiveTrueAndTeacher(UUID id);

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
    Optional<Meeting> findByMeetingId(String meetingId);
    Optional<Meeting> findByTeacherClassTimesId(int classTimeId);

    List<Meeting> findAllByTeacherClassTimesClassesId(Integer classId);
}
