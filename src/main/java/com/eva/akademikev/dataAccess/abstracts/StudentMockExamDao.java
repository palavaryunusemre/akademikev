package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentMockExam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentMockExamDao extends JpaRepository<StudentMockExam,Long> {
    List<StudentMockExam> findAllByMockExamId(UUID id);
    Optional<StudentMockExam> findByMockExamIdAndUsersId(UUID id, UUID currentUserId);
    Optional<StudentMockExam> findByUsersIdAndMockExamId(UUID studentId, UUID mockExamId);
}
