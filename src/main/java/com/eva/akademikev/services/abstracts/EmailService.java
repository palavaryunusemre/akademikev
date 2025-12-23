package com.eva.akademikev.services.abstracts;

import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.enums.CouponType;
import com.eva.akademikev.types.dtos.output.MeetingNotificationOutput;
import com.eva.akademikev.types.request.MeetingDateUpdateRequest;

public interface EmailService {
    void sendSimpleMessage(String to, String subject, String text);
    void sendPasswordResetEmail(String to, String userName, String verificationCode);
    void sendVerificationEmail(String to, String userName, String verificationUrl);
    void sendStudentMeetingNotification(MeetingNotificationOutput meetingNotificationOutput);
    void sendTeacherMeetingNotification(MeetingNotificationOutput meetingNotificationOutput);
    void sendBackUpEmail(String backupFilePath);
    void sendLessonTimeUpdate(MeetingDateUpdateRequest request);
    void sendTeacherRecourse(String email, String firstName, String lastName, String phoneNumber);
    void sendCouponCode(String to, String userName, String couponCode, CouponType couponType);
    void sendNewSubscriptionNotification(String to, String userName, String className);
    void sendCourseRequest(User user, String exam, String note);
    void sendErrorMessage(String message);
    void sendCustomTestSuccessNotification(User user, String testName);
    void sendCustomTestErrorNotification(User user, String error);
}
