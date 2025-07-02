package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class EducationPackageLessonTimeOutput {
    private Long id;
    private LocalDateTime time;
    private Long educationPackageLessonsId;
    private String educationPackageLessonsName;
    private String teacherName;
}
