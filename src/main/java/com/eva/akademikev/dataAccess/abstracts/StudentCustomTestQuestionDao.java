package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentCustomTestQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StudentCustomTestQuestionDao extends JpaRepository<StudentCustomTestQuestion,Long> {
    List<StudentCustomTestQuestion> findAllByStudentCustomTestUsersIdAndQuestionPoolLessonExamId(UUID id, Integer lessonExamId);
}
