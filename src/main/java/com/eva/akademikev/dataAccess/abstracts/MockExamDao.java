package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.MockExam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MockExamDao extends JpaRepository<MockExam, UUID> {
    List<MockExam> findAllByOrderByIdAsc();

    List<MockExam> findAllByStatus(boolean b);
}
