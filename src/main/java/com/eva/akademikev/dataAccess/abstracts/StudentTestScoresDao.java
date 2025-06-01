package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentTestScores;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentTestScoresDao extends JpaRepository<StudentTestScores,Long> {

}
