package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentQuestion;
import com.eva.akademikev.types.dtos.output.CheckTestResultOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentQuestionDao extends JpaRepository<StudentQuestion,Integer> {
    @Query("FROM StudentQuestion sq WHERE sq.question.id = :questionId AND sq.studentTest.userStudent.id = :studentId")
    StudentQuestion findByStudentAndQuestion(UUID studentId, int questionId);
    Optional<StudentQuestion> findByStudentTestTestId(int id);
    @Modifying
    void deleteAllByStudentTestTestId(int id);

    List<StudentQuestion> findAllByStudentTestTestId(Integer id);

    List<StudentQuestion> findAllByStudentTestUserStudentIdAndStudentTestTestId(UUID currentUserId, Integer id);
}
