package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentGeneralScores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface StudentGeneralScoreDao extends JpaRepository<StudentGeneralScores,Long> {
    Optional<StudentGeneralScores> findByUsersId(UUID currentUserId);
    @Query(value = """
    SELECT ranking FROM (
        SELECT id, student, 
               ROW_NUMBER() OVER (ORDER BY overall_success_rate DESC) as ranking
        FROM student_general_scores
    ) ranked 
    WHERE student = :userId
    """, nativeQuery = true)
    Optional<Long> findStudentRankingByUserId(UUID userId);
}
