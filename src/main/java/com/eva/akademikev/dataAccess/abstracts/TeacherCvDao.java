package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.TeacherCv;
import com.eva.akademikev.types.response.TeacherCvResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface TeacherCvDao extends JpaRepository<TeacherCv, Integer> {
    boolean existsByUsersId(UUID id);
    @Modifying
    @Query("update TeacherCv set cv = :text where id = :id")
    int update(Integer id, String text);
    @Query("select new com.eva.akademikev.types.response.TeacherCvResponse(id,cv) from TeacherCv where users.id = :id")
    TeacherCvResponse findByUserId(UUID id);
}
