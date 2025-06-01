package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.LessonExam;
import com.eva.akademikev.types.dtos.output.LessonExamOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LessonExamDao extends JpaRepository<LessonExam, Integer> {
    @Query("From LessonExam Where id = :id")
    LessonExam getById(int id);
    @Query("SELECT le FROM LessonExam le WHERE le.lesson.id = :lessonId AND le.subExam.id = :subExamId")
    LessonExam control(int subExamId, int lessonId);
    @Query("Select new com.eva.akademikev.types.dtos.output.LessonExamOutput(l.id, l.lesson.name, l.subExam.id) From LessonExam l Where l.subExam.id = :subExamId")
    List<LessonExamOutput> getLessonExam(int subExamId);
    @Query("Select le.subExam.id From LessonExam le Where le.id = :id")
    Integer getSubExamId(int id);
    Optional<LessonExam> findBySubExamIdAndLessonId(int subExamId, int lessonId);
}
