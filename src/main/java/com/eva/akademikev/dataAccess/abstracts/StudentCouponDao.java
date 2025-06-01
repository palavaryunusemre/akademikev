package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentCoupon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentCouponDao extends JpaRepository<StudentCoupon,Long> {
    Optional<StudentCoupon> findByCouponCode(String coupon);
    List<StudentCoupon> findByPaymentClassesPaymentsUsersId(UUID studentId);
}
