package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CommentDao extends JpaRepository<Comment, Integer> {
    @Query("SELECT c.id, c.text, " +
            "u.firstName, u.lastName, " +
            "au.firstName, au.lastName, ac.text, " +
            "t.id, ac.id " +
            "FROM Comment c " +
            "LEFT JOIN c.answerComments ac " +
            "JOIN c.user u " +
            "JOIN c.test t " +
            "LEFT JOIN ac.user au " +
            "WHERE t.id = :testId " +
            "ORDER BY c.createdAt DESC, ac.createdAt ASC")
    List<Object[]> getTestCommentsWithAnswers(int testId);
    @Query("FROM Comment WHERE id = :id")
    Comment getById(int id);
}
