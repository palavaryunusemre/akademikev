package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface QuestionDao extends JpaRepository<Question, Integer> {
    @Modifying
    @Query("DELETE FROM Question WHERE test.id = :id")
    int delete(int id);
    @Query("FROM Question WHERE id = :id")
    Question getById(int id);
    List<Question> findAllByTestId(int testId);
    void deleteAllByTestId(int id);
}
