package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.Contract;
import com.eva.akademikev.types.response.ContractResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ContractDao extends JpaRepository<Contract,Integer> {
    ContractResponse findByCode(String code);
    @Query("SELECT new com.eva.akademikev.types.response.ContractResponse(c.id, c.name, c.contract, c.code) FROM Contract c")
    List<ContractResponse> findCustomAll();
    @Modifying
    @Query("update Contract set name = :name, contract = :contract, code = :code where id = :id")
    int update(Integer id, String name, String contract, String code);
}
