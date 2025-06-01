package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.PaymentReportClasses;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentReportClassesDao extends JpaRepository<PaymentReportClasses, Long> {
}
