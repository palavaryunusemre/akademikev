package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.EducationPackageLessonTime;
import com.eva.akademikev.entities.concretes.TeacherClassTimes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface EducationPackageLessonTimeDao extends JpaRepository<EducationPackageLessonTime,Long> {
    boolean existsByTimeAndEducationPackageClassesId(LocalDateTime lessonTime, Long classesId);
    @Query(value = "SELECT eplt.* FROM education_package_lesson_time eplt " +
            "JOIN education_package_classes epc ON eplt.education_package_classes = epc.id " +
            "WHERE epc.id = :classesId " +
            "AND eplt.id != :timeId " +
            "AND (" +
            "(eplt.time <= :date AND eplt.time + (epc.lesson_time || ' minutes')::INTERVAL > :date) OR " +
            "(eplt.time < :oneHourAfter AND eplt.time + (epc.lesson_time || ' minutes')::INTERVAL >= :oneHourAfter) OR " +
            "(eplt.time >= :date AND eplt.time < :oneHourAfter)" +
            ")", nativeQuery = true)
    List<EducationPackageLessonTime> control(Long classesId, LocalDateTime date, LocalDateTime oneHourAfter, Long timeId);

    List<EducationPackageLessonTime> findAllByEducationPackageClassesId(Long id);
    @Query("SELECT eplt FROM EducationPackageLessonTime eplt " +
            "JOIN eplt.educationPackageClasses epc " +
            "JOIN EducationPackageLessonTeacher eplt_teacher ON eplt_teacher.educationPackageClasses = epc " +
            "AND eplt_teacher.educationPackageLessons = eplt.educationPackageLessons " +
            "WHERE eplt_teacher.users.id = :teacherId " +
            "AND eplt.time > :oneHoursAgo " +
            "ORDER BY eplt.time")
    List<EducationPackageLessonTime> findTeacherLessonTimesForCurrentWeek(UUID teacherId, LocalDateTime oneHoursAgo);
}
