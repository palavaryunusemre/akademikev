package com.eva.akademikev.types.dtos.output;

import com.eva.akademikev.enums.ClassType;

public record TeacherClassOutput(Integer classId, String className, String subExamName, String lessonName, ClassType classType, Long count, Double price, Double discount, Double discountPrice, String discountText) {
}
