package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.Exam;
import com.eva.akademikev.types.dtos.output.ExamOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ExamDao extends JpaRepository<Exam, Integer> {
    @Query("From Exam Where id = :id")
    Exam getExamById(int id);
    @Query(value = "Select new com.eva.akademikev.types.dtos.output.ExamOutput (e.id, e.name) AS name From Exam e")
    List<ExamOutput> getExam();
}
