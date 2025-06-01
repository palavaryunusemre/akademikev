package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.SubExam;
import com.eva.akademikev.types.dtos.output.GetAllSubExam;
import com.eva.akademikev.types.dtos.output.SubExamOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SubExamDao extends JpaRepository<SubExam,Integer> {

    @Query("From SubExam Where id = :id")
    SubExam getById(int id);

    @Query("Select new com.eva.akademikev.types.dtos.output.SubExamOutput(s.id, s.exam.id, s.name) From SubExam s Where s.exam.id = :id")
    List<SubExamOutput> getSubExams(int id);

    @Query("SELECT new com.eva.akademikev.types.dtos.output.GetAllSubExam(s.id, s.name) FROM SubExam s")
    List<GetAllSubExam> get();
}
