package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.QuestionPool;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionPoolDao extends JpaRepository<QuestionPool,Long> {
    List<QuestionPool> findAllByLessonExamId(int id);
}
