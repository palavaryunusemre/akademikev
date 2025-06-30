package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.EducationPackageLessons;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EducationPackageLessonsDao extends JpaRepository<EducationPackageLessons,Long> {
    List<EducationPackageLessons> findByEducationPackageId(Long educationPackageId);

    List<EducationPackageLessons> findAllByIdNotAndEducationPackageIdAndLessonExamId(Long id, Long educationPackageId, Integer lessonExamId);

    Optional<EducationPackageLessons> findByEducationPackageIdAndLessonExamId(Long educationPackageId, Integer lessonExamId);
}
