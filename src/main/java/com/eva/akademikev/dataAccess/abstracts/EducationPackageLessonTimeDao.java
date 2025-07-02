package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.EducationPackageLessonTime;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public interface EducationPackageLessonTimeDao extends JpaRepository<EducationPackageLessonTime,Long> {
    boolean existsByTimeAndEducationPackageLessonsId(LocalDateTime lessonTime, Long lessonId);
}
