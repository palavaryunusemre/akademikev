package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.PaymentReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentReportDao extends JpaRepository<PaymentReport, Long> {
}
