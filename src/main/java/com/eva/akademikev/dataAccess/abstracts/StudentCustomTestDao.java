package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentCustomTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StudentCustomTestDao extends JpaRepository<StudentCustomTest,Long> {
    Optional<StudentCustomTest> findTopByUsersIdOrderByCreatedAtDesc(UUID userId);
}
