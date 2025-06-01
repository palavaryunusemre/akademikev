package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.PaymentClasses;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentClassesDao extends JpaRepository<PaymentClasses, Long> {
    List<PaymentClasses> findByPaymentsMerchantOid(String merchantOid);
}
