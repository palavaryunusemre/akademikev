package com.eva.akademikev.types.request;

import com.eva.akademikev.utilities.validation.abstracts.UniqueElements;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class EducationPackageLessonRequest {
    @NotNull(message = "Ders seçilmelidir!")
    private Integer lessonExamId;
    @NotNull(message = "Haftalık ders saati belirtilmelidir!")
    private Integer weeklyLessonHours;
    @NotNull(message = "Toplam ders saati belirtilmelidir!")
    private Integer totalLessonHours;
}
