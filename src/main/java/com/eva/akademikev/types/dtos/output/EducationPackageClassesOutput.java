package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class EducationPackageClassesOutput {
    private Long id;
    private String name;
    private Integer quota;
    private Integer lessonTime;
    private Long educationPackageId;
    private String educationPackageName;
    private List<EducationPackageLessonTimeOutput> educationPackageLessonTimeOutputList;
}
