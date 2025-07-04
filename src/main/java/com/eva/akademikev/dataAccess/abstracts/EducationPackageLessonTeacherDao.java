package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.EducationPackageLessonTeacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EducationPackageLessonTeacherDao extends JpaRepository<EducationPackageLessonTeacher,Long> {
    Optional<EducationPackageLessonTeacher> findByEducationPackageClassesIdAndEducationPackageLessonsId(Long educationPackageClassesId, Long educationPackageLessonsId);
}
