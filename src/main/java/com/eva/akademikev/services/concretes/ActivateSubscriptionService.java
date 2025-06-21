package com.eva.akademikev.services.concretes;

import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.services.abstracts.EmailService;
import com.eva.akademikev.types.dtos.input.ProductInput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static com.eva.akademikev.config.CacheConstants.SEARCH_TEACHER;
import static com.eva.akademikev.config.CacheConstants.TEACHERS;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivateSubscriptionService {
    private final SubscriptionDao subscriptionDao;
    private final StudentNotesDao studentNotesDao;
    private final StudentMockExamDao studentMockExamDao;
    private final MockExamDao mockExamDao;
    private final TeacherClassTimeDao teacherClassTimeDao;
    private final SubscriptionTypeDao subscriptionTypeDao;
    private final ClassesDao classesDao;
    private final StudentTeacherDao studentTeacherDao;
    private final UserDao userDao;
    private final ShoppingCartDao shoppingCartDao;
    private final StudentCouponDao studentCouponDao;
    private final EmailService emailService;
    private final EducationPackageDao educationPackageDao;
    private final EducationPackageSubscriptionDao educationPackageSubscriptionDao;

    public void activateSubscription(UUID studentId, ShoppingCart shoppingCart, String merchantOid) {
        if (shoppingCart.getClasses() != null) {
            activateClassesSubscription(shoppingCart, studentId);
        } else if (shoppingCart.getMockExam() != null) {
            activateMockExamSubscription(shoppingCart, studentId);
        } else if (shoppingCart.getEducationPackage() != null) {
            activateEducationPackageSubscription(shoppingCart, studentId);
        }
        setShoppingCart(studentId, shoppingCart, merchantOid);
    }

    @CacheEvict(value = {TEACHERS, SEARCH_TEACHER}, allEntries = true)
    private void activateClassesSubscription(ShoppingCart shoppingCart, UUID studentId) {
        Classes classes = shoppingCart.getClasses();
        UUID teacherId = classes.getUser().getId();
        User student = userDao.getUserById(studentId);
        Optional<SubscriptionType> subscriptionType = subscriptionTypeDao.findByClassType(classes.getClassType());
        List<TeacherClassTimes> classTimes = teacherClassTimeDao.findAllByClassesId(classes.getId());
        classTimes.sort(Comparator.comparing(TeacherClassTimes::getDate));
        LocalDateTime firstClassDate = classTimes.get(0).getDate();
        LocalDateTime lastClassDate = classTimes.get(classTimes.size() - 1).getDate();
        LocalDate startDate = firstClassDate.toLocalDate().minusDays(1);
        LocalDateTime startDateTime = startDate.atTime(23, 59, 59);
        LocalDate endDate = lastClassDate.toLocalDate().plusDays(3);
        LocalDateTime endDateTime = endDate.atStartOfDay();

        Subscription subscription = Subscription.builder()
                .status(true)
                .startDate(startDateTime)
                .endDate(endDateTime)
                .subscriptionType(subscriptionType.get())
                .classes(classes)
                .discountProportion(subscriptionType.get().getDiscounts() != null ? subscriptionType.get().getDiscounts().getProportion() : null)
                .build();
        subscriptionDao.save(subscription);

        if (ClassType.INDIVIDUAL.equals(classes.getClassType())) {
            StudentNotes studentNotes = StudentNotes.builder()
                    .notes(shoppingCart.getNotes())
                    .classes(classes)
                    .users(student)
                    .status(false)
                    .build();
            studentNotesDao.save(studentNotes);
        }
        StudentTeacher studentTeacher = StudentTeacher.builder()
                .userStudent(student)
                .userTeacher(userDao.getUserById(teacherId))
                .subscription(subscription)
                .build();
        studentTeacherDao.save(studentTeacher);
        if (classes.getQuota() == subscriptionDao.findByClassesIdAndStatus(classes.getId(), true).size()) {
            classes.setNewSubscriptions(false);
            classesDao.save(classes);
        }
    }

    private void activateMockExamSubscription(ShoppingCart shoppingCart, UUID studentId) {
        StudentMockExam studentMockExam = StudentMockExam.builder()
                .mockExam(shoppingCart.getMockExam())
                .users(userDao.findById(studentId).get())
                .build();
        studentMockExamDao.save(studentMockExam);
    }

    private void activateEducationPackageSubscription(ShoppingCart shoppingCart, UUID studentId) {
        EducationPackageSubscription educationPackageSubscription = EducationPackageSubscription.builder()
                .educationPackage(shoppingCart.getEducationPackage())
                .users(userDao.findById(studentId).get())
                .build();
        educationPackageSubscriptionDao.save(educationPackageSubscription);
    }

    private void setShoppingCart(UUID studentId, ShoppingCart shoppingCart, String merchantOid) {
        if (shoppingCart.getClasses() != null) {
            shoppingCart.setStatus(false);
            shoppingCart.setMerchantOid(merchantOid);
            shoppingCartDao.save(shoppingCart);
            if (shoppingCart.getCoupons() != null) {
                StudentCoupon studentCoupon = studentCouponDao.findByCouponCode(shoppingCart.getCoupons().getCouponCode()).get();
                studentCoupon.setStatus(true);
                studentCouponDao.save(studentCoupon);
            }
            Optional<Classes> classes = classesDao.findById(shoppingCart.getClasses().getId());
            classes.ifPresent(value -> emailService.sendNewSubscriptionNotification(
                    value.getUser().getEmail(),
                    value.getUser().getFirstName() + " " + value.getUser().getLastName(),
                    value.getClassName()
            ));
        } else if (shoppingCart.getMockExam() != null) {
            shoppingCart.setStatus(false);
            shoppingCart.setMerchantOid(merchantOid);
            shoppingCartDao.save(shoppingCart);
        } else if (shoppingCart.getEducationPackage() != null) {
            shoppingCart.setStatus(false);
            shoppingCart.setMerchantOid(merchantOid);
            shoppingCartDao.save(shoppingCart);
        }
    }
}
