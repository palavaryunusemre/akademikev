package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.Lesson;
import com.eva.akademikev.types.dtos.output.GetLessonOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LessonDao extends JpaRepository<Lesson, Integer> {
    @Query("From Lesson Where id = :id")
    Lesson getById(int id);
    @Query("SELECT new com.eva.akademikev.types.dtos.output.GetLessonOutput(l.id, l.name) FROM Lesson l")
    List<GetLessonOutput> getAll();
}
