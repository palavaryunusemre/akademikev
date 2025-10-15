package com.eva.akademikev.types.dtos.output;

import java.util.UUID;

public interface TeacherProjectionOutput {
    UUID getTeacherId();
    String getNickName();
    String getPictureUrl();
    String getExamName();
    Long getTestCount();
    Long getQuestionCount();
    String getLessonName();
    String getIban();
    String getPhoneNumber();
    Long getIdentityNumber();
    String getEmail();
    String getFirstName();
    String getLastName();
    Long getStudentCount();
    Long getClassCount();
    String getVideoUrl();
    String getCouponCode();
}
