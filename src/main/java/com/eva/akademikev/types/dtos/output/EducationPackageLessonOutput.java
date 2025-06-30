package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class EducationPackageLessonOutput {
    private Long id;
    private Integer lessonExamId;
    private String lessonExamName;
    private Integer weeklyLessonHours;
    private Integer totalLessonHours;
}
