package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentCustomTest;
import com.eva.akademikev.entities.concretes.StudentCustomTestQuestion;
import com.eva.akademikev.types.dtos.output.GetCustomTestOutput;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentCustomTestDao extends JpaRepository<StudentCustomTest,Long> {
    Optional<StudentCustomTest> findTopByUsersIdOrderByCreatedAtDesc(UUID userId);
    List<StudentCustomTest> findByUsersId(UUID id);
    Optional<StudentCustomTest> findByIdAndUsersId(Long id, UUID userId);
}
