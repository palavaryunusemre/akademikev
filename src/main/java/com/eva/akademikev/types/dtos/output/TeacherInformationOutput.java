package com.eva.akademikev.types.dtos.output;

public record TeacherInformationOutput(String firstName, String lastName, String email, String phone,Boolean visibleAccount, Long testCount, Long subscriptionCount, Long questionCount,String nickName, String identityNumber,String address) {
}
