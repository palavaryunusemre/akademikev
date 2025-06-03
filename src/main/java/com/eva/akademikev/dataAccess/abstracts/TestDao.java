package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.Test;
import com.eva.akademikev.types.response.StudentGetAllTestResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface TestDao extends JpaRepository<Test, Integer> {
    @Query("FROM Test WHERE id = :id")
    Test getById(int id);

    @Query("SELECT " +
            "t.id, " +
            "t.title, " +
            "t.draft, " +
            "t.teacherLessonSubjectId.teacherLesson.userTeacher.id, " +
            "COUNT(DISTINCT q.id), " +
            "COUNT(DISTINCT t.id), " +
            "t.teacherLessonSubjectId.teacherLesson.userTeacher.nickName, " +
            "t.teacherLessonSubjectId.name, " +
            "t.teacherLessonSubjectId.teacherLesson.lessonExam.subExam.exam.name, " +
            "t.teacherLessonSubjectId.id " +
            "FROM Test t " +
            "LEFT JOIN t.questions q " +
            "WHERE t.teacherLessonSubjectId.teacherLesson.userTeacher.id = :id AND t.draft = :draft " +
            "GROUP BY t.id, " +
            "t.title, " +
            "t.draft, " +
            "t.teacherLessonSubjectId.teacherLesson.userTeacher.id, " +
            "t.teacherLessonSubjectId.teacherLesson.userTeacher.nickName, " +
            "t.teacherLessonSubjectId.name, " +
            "t.teacherLessonSubjectId.teacherLesson.lessonExam.subExam.exam.name," +
            "t.teacherLessonSubjectId.id ")
    List<Object[]> getTeacherAllTest(UUID id, boolean draft);

    @Modifying
    @Query("UPDATE Test SET title = :title, description = :description, draft = :draft WHERE id = :id")
    int updateTest(int id, String title, String description, boolean draft);

    @Query("SELECT t.id as testId, t.title, t.description, t.draft, t.teacherLessonSubjectId.id, " +
            "q.id as questionId, q.question, q.correctOption, q.optionA, q.optionB, q.optionC, q.optionD, q.optionE, q.index, q.typeA, q.typeB, q.typeC, q.typeD, q.typeE, q.typeQuestion " +
            "FROM Test t " +
            "LEFT JOIN t.questions q " +
            "WHERE t.id = :id " +
            "ORDER BY q.index")
    List<Object[]> getTest(int id);

    List<Test> findByTeacherLessonSubjectIdTeacherLessonUserTeacherIdAndDraft(UUID id,boolean draft);

    @Query("SELECT COUNT(t) FROM Test t " +
            "WHERE t.teacherLessonSubjectId.teacherLesson.userTeacher.id = :teacherId " +
            "AND t.draft = false")
    long countTestsByTeacherIdAndDraft(@Param("teacherId") UUID teacherId);
}