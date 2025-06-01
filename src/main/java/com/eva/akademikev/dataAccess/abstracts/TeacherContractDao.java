package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.TeacherContract;
import com.eva.akademikev.types.dtos.output.TeacherContractOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface TeacherContractDao extends JpaRepository<TeacherContract,Integer> {
    boolean existsByUsersId(UUID id);
    @Query("select new com.eva.akademikev.types.dtos.output.TeacherContractOutput(id,users.email,contract) from TeacherContract")
    List<TeacherContractOutput> getTeacherContract();
}
