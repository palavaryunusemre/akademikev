package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentMockExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StudentMockExamQuestionDao extends JpaRepository<StudentMockExamQuestion,Long> {
    List<StudentMockExamQuestion> findAllByStudentMockExamMockExamIdAndStudentMockExamUsersId(UUID id, UUID currentUserId);
}
