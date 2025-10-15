package com.eva.akademikev.types.dtos.output;

import java.util.List;
import java.util.UUID;

public record ActiveTeacherOutput(UUID teacherId,String nickName,String pictureUrl,List<String> examNames,Long testCount,Long questionCount,String iban,String phoneNumber, Long identityId, String email, String firstName, String lastName,int subscriptionCount,String videoUrl,String couponCode) {}
