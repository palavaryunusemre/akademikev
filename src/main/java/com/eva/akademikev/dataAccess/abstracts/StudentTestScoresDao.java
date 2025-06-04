package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentTestScores;
import com.eva.akademikev.types.dtos.output.AllTestScoresOutput;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StudentTestScoresDao extends JpaRepository<StudentTestScores,Long> {

    List<StudentTestScores> findAllByStudentTestUserStudentId(UUID currentUserId);
}
