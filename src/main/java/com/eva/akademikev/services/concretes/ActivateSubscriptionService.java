package com.eva.akademikev.services.concretes;

import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.types.dtos.input.ProductInput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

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

    public void activateSubscription(UUID studentId, ProductInput productInput) {
        if(productInput.getClasses() != null){
            activateClassesSubscription(productInput,studentId);
        } else if(productInput.getMockExam() != null){
            activateMockExamSubscription(productInput,studentId);
        }
    }
    private void activateClassesSubscription(ProductInput productInput, UUID studentId){
        Classes classes = classesDao.findById(productInput.getClasses()).get();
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
                    .notes(productInput.getNotes())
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
    private void activateMockExamSubscription(ProductInput productInput, UUID studentId){
        StudentMockExam studentMockExam = StudentMockExam.builder()
                .mockExam(mockExamDao.findById(productInput.getMockExam()).get())
                .users(userDao.findById(studentId).get())
                .build();
        studentMockExamDao.save(studentMockExam);
    }
}
