package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentMockExamScores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface StudentMockExamScoresDao extends JpaRepository<StudentMockExamScores,Long> {
    @Query(value = "SELECT smes.id AS student_mock_exam_id, smes.scores, smes.net, RANK() OVER (ORDER BY smes.scores DESC) AS rank " +
            "FROM student_mock_exam_scores smes " +
            "JOIN student_mock_exam sme ON smes.student_mock_exam = sme.id " +
            "JOIN mock_exam me ON sme.mock_exam_id = me.id " +
            "WHERE me.id = :id", nativeQuery = true)
    List<Object[]> findScoresAndRankByStudentMockExamMockExamId(UUID id);
}
