package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.TeacherLessonSubject;
import com.eva.akademikev.types.dtos.output.TeacherLessonSubjectsOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface TeacherLessonSubjectDao extends JpaRepository<TeacherLessonSubject, Integer> {
    @Query("SELECT new com.eva.akademikev.types.dtos.output.TeacherLessonSubjectsOutput(tls.id, tls.name, tls.teacherLesson.lessonExam.lesson.name, tls.teacherLesson.lessonExam.subExam.exam.name, tls.teacherLesson.lessonExam.subExam.name) FROM TeacherLessonSubject tls WHERE tls.teacherLesson.id = :id")
    List<TeacherLessonSubjectsOutput> getOneLessonSubjects(int id);
    @Query("FROM TeacherLessonSubject WHERE id = :id")
    TeacherLessonSubject getById(int id);
    @Query("SELECT new com.eva.akademikev.types.dtos.output.TeacherLessonSubjectsOutput(tls.id, tls.name, tls.teacherLesson.lessonExam.lesson.name, tls.teacherLesson.lessonExam.subExam.exam.name, tls.teacherLesson.lessonExam.subExam.name) FROM TeacherLessonSubject tls WHERE tls.teacherLesson.userTeacher.id = :id")
    List<TeacherLessonSubjectsOutput> getSubjects(UUID id);

    @Modifying
    @Query("Update TeacherLessonSubject Set name = :name Where id = :id")
    int updateSubject(int id, String name);
}
