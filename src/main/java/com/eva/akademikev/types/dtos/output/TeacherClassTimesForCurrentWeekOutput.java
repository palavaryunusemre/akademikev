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
public class TeacherClassTimesForCurrentWeekOutput {
    int id;
    Integer classId;
    LocalDateTime date;
    String className;
    Long educationPackageLessonTimeId;
}
