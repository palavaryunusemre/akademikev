package com.eva.akademikev.types.dtos.output;

import com.eva.akademikev.enums.ClassType;

import java.util.UUID;

public record ClassWithTeacherOutput(
        Integer classId,
        String className,
        ClassType classType,
        Integer quota,
        Long studentCount,
        Long remainingSlots,
        String subExamName,
        Double teacherEarnings,
        UUID teacherId,
        String teacherName,
        String teacherEmail,
        Long teacherIdentityNumber
) {
}
