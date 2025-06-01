package com.eva.akademikev.services.concretes;

import com.eva.akademikev.dataAccess.abstracts.StudentCouponDao;
import com.eva.akademikev.dataAccess.abstracts.StudentTeacherDao;
import com.eva.akademikev.dataAccess.abstracts.UserDao;
import com.eva.akademikev.entities.concretes.StudentCoupon;
import com.eva.akademikev.entities.concretes.StudentTeacher;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.enums.CouponType;
import com.eva.akademikev.services.abstracts.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CouponService {
    private static final int COUPON_LENGTH = 5;
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private final StudentCouponDao studentCouponDao;
    private final StudentTeacherDao studentTeacherDao;
    private final EmailService emailService;
    private final UserDao userDao;
    private final Random random = new Random();

    @Transactional
    public void coupon(UUID studentId) {
        List<StudentTeacher> studentTeacher = studentTeacherDao.findAllByUserStudentId(studentId);
        if (!studentTeacher.isEmpty()) {
            Optional<User> user = userDao.findById(studentId);
            int currentCouponCount = studentCouponDao.findByPaymentClassesPaymentsUsersId(studentId).size();

            if (studentTeacher.size() > 3 && currentCouponCount == 0) {
                String coupon = createSpecialCoupon();
                StudentCoupon studentCoupon = StudentCoupon.builder()
                        .couponCode(coupon)
                        .status(false)
                        .build();
                studentCouponDao.save(studentCoupon);
                user.ifPresent(value -> emailService.sendCouponCode(value.getEmail(), value.getFirstName() + " " + value.getLastName(), coupon, CouponType.SPECIAL));
            }
            if (studentTeacher.size() > 5 && currentCouponCount == 0) {
                String coupon = createGeneralCoupon();
                StudentCoupon studentCoupon = StudentCoupon.builder()
                        .couponCode(coupon)
                        .status(false)
                        .build();
                studentCouponDao.save(studentCoupon);
                user.ifPresent(value -> emailService.sendCouponCode(value.getEmail(), value.getFirstName() + " " + value.getLastName(), coupon, CouponType.GENERAL));
            }
            else if (studentTeacher.size() > 5 && currentCouponCount == 1) {
                String coupon = createGeneralCoupon();
                StudentCoupon studentCoupon = StudentCoupon.builder()
                        .couponCode(coupon)
                        .status(false)
                        .build();
                studentCouponDao.save(studentCoupon);
                user.ifPresent(value -> emailService.sendCouponCode(value.getEmail(), value.getFirstName() + " " + value.getLastName(), coupon, CouponType.GENERAL));
            }
        }
    }

    private String createSpecialCoupon() {
        String coupon = null;
        do {
            StringBuilder sb = new StringBuilder(COUPON_LENGTH);
            for (int i = 0; i < COUPON_LENGTH; i++) {
                int randomIndex = random.nextInt(CHARS.length());
                sb.append(CHARS.charAt(randomIndex));
            }
            coupon = "REH" + sb.toString();

        } while (studentCouponDao.findByCouponCode(coupon).isPresent());
        return coupon;
    }

    private String createGeneralCoupon() {
        String coupon = null;
        do {
            StringBuilder sb = new StringBuilder(COUPON_LENGTH);
            for (int i = 0; i < COUPON_LENGTH; i++) {
                int randomIndex = random.nextInt(CHARS.length());
                sb.append(CHARS.charAt(randomIndex));
            }
            coupon = sb.toString();

        } while (studentCouponDao.findByCouponCode(coupon).isPresent());
        return coupon;
    }
}
