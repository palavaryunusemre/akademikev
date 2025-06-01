package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentNotes;
import com.eva.akademikev.types.dtos.output.StudentNotesOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface StudentNotesDao extends JpaRepository<StudentNotes,Long> {
    @Query("select new com.eva.akademikev.types.dtos.output.StudentNotesOutput(id,users.email,concat(users.firstName, ' ', users.lastName),notes,classes.className) from StudentNotes where classes.user.id = :id and status = false")
    List<StudentNotesOutput> findByClassesUserId(UUID id);
}
