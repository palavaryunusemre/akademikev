package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.AnswerComment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerCommentDao extends JpaRepository<AnswerComment,Integer> {
}
