package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.TeacherLesson;
import com.eva.akademikev.types.dtos.output.TeacherLessonOutput;
import com.eva.akademikev.types.dtos.output.TeacherSubExamOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.*;

public interface TeacherLessonDao extends JpaRepository<TeacherLesson,Integer> {
    @Query("FROM TeacherLesson WHERE id = :id")
    TeacherLesson getById(int id);

    @Query("From TeacherLesson tl Where tl.userTeacher.id = :teacherId AND tl.lessonExam.subExam.id = :subExamId")
    TeacherLesson findBySubExamAndTeacher(int subExamId, UUID teacherId);
    @Query("SELECT new com.eva.akademikev.types.dtos.output.TeacherLessonOutput(id, lessonExam.lesson.name, lessonExam.subExam.name, lessonExam.subExam.exam.name) " +
            "FROM TeacherLesson " +
            "WHERE userTeacher.id = :id")
    List<TeacherLessonOutput> getLesson(UUID id);
    @Query("SELECT userTeacher.id, userTeacher.nickName, userTeacher.pictureUrl, lessonExam.subExam.exam.name, lessonExam.subExam.exam.id, lessonExam.lesson.name,lessonExam.subExam.name FROM TeacherLesson WHERE lessonExam.subExam.exam.id = :id AND userTeacher.visibleAccount = true AND userTeacher.superActivate = true")
    List<Object[]> getRecommendTeachers(int id);

    @Query("FROM TeacherLesson WHERE userTeacher.id = :teacherId AND lessonExam.id = :id")
    TeacherLesson control(UUID teacherId, int id);

    @Query("SELECT new com.eva.akademikev.types.dtos.output.TeacherSubExamOutput(lessonExam.subExam.id, lessonExam.subExam.name, lessonExam.lesson.name) " +
            "FROM TeacherLesson " +
            "WHERE userTeacher.id = :id")
    List<TeacherSubExamOutput> getSubExam(UUID id);
    @Query("SELECT tl FROM TeacherLesson tl WHERE tl.userTeacher.id = :teacherId ORDER BY tl.id LIMIT 1")
    Optional<TeacherLesson> findFirstByUserTeacherId(UUID teacherId);
    List<TeacherLesson> findAllByUserTeacherId(UUID teacherId);

    Optional<TeacherLesson> findByUserTeacherIdAndLessonExamLessonId(UUID id, int i);

    List<TeacherLesson> findAllByLessonExamIdAndUserTeacherSuperActivate(Integer id,Boolean superActivate);
}
