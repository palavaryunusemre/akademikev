package com.eva.akademikev.types.dtos.output;

import com.eva.akademikev.enums.ClassType;

public record ClassStudentCountOutput(Integer classId, String className, ClassType classType, Integer quota, Long studentCount, Long remainingSlots, String subExamName,Double teacherEarnings) {
}
