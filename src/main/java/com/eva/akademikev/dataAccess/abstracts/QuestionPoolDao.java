package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.QuestionPool;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface QuestionPoolDao extends JpaRepository<QuestionPool,Long> {
    List<QuestionPool> findAllByLessonExamId(int id);
    @Query(value = """
    SELECT qp.*
    FROM question_pool qp
    WHERE qp.lesson_exam = :lessonExamId
      AND qp.id NOT IN (
          SELECT sctq.question_pool
          FROM student_custom_test sct
          JOIN student_custom_test_question sctq ON sctq.student_custom_test = sct.id
          WHERE sct.student_id = :userId
            AND sct.lesson_exam = :lessonExamId
            AND sct.status = false
      )
      AND qp.id NOT IN (
          SELECT sctq.question_pool
          FROM student_custom_test sct
          JOIN student_custom_test_question sctq ON sctq.student_custom_test = sct.id
          WHERE sct.student_id = :userId
            AND sct.lesson_exam = :lessonExamId
            AND sct.status = true
            AND sctq.status = false
      )
    """, nativeQuery = true)
    List<QuestionPool> findAvailableQuestionsForUser(UUID userId,Integer lessonExamId);
}
