package com.eva.akademikev.types.dtos.output;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record TeacherEarningsReportOutput(
        UUID teacherId,
        String teacherName,
        String email,
        Long teacherIdentityNumber,
        String iban,
        List<ClassStudentCountOutput> classes,
        Map<String, Double> combinedEarnings,
        Double totalEarnings,
        Integer individualClassCount,
        Integer groupClassCount,
        Integer totalClassCount,
        List<StudentDiscountInfoOutput> students
) {}
