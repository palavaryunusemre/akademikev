package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentDao extends JpaRepository<Payment,Integer> {
    Optional<Payment> findByMerchantOid(String merchantOid);
}
