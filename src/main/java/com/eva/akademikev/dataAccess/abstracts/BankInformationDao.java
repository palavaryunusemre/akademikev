package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.BankInformation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BankInformationDao extends JpaRepository<BankInformation,Long> {
    Optional<BankInformation> findByUsersId(UUID id);
}
