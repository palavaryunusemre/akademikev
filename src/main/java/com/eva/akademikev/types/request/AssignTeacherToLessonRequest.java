package com.eva.akademikev.types.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class AssignTeacherToLessonRequest {
    @NotNull(message = "Öğretmen seçilmelidir!")
    private UUID teacherId;
    @NotNull(message = "Sınıf seçilmelidir!")
    private Long educationPackageClassesId;
    @NotNull(message = "Ders seçilmelidir!")
    private Long educationPackageLessonsId;
}
