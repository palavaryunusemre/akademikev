package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.MockExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MockExamQuestionDao extends JpaRepository<MockExamQuestion,Long> {
    List<MockExamQuestion> findAllByMockExamId(UUID id);
    List<MockExamQuestion> findAllByMockExamIdOrderByIdAsc(UUID id);
    List<MockExamQuestion> findAllByMockExamIdAndMockExamStatusOrderByIdAsc(UUID id, boolean status);
}
