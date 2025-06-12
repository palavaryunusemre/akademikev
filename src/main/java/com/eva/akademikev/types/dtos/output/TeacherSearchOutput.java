package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class TeacherSearchOutput {
    private UUID teacherId;
    private String teacherName;
    private String pictureUrl;
    private Set<String> examNames;
    private long testCount;
    private long questionCount;
    private String lessonName;
    private Long studentCount;
    private Long classCount;
    private String videoUrl;
}
