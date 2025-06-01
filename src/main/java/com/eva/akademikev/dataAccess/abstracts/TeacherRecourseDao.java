package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.TeacherRecourse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TeacherRecourseDao extends JpaRepository<TeacherRecourse, Long> {
    Optional<TeacherRecourse> findByEmail(String email);
}
