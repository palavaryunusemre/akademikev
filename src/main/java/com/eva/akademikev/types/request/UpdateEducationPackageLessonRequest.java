package com.eva.akademikev.types.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UpdateEducationPackageLessonRequest {
    @NotNull(message = "Güncellenecek veri seçilmedi!")
    private Long id;
    @NotNull(message = "Ders seçilmelidir!")
    private Integer lessonExamId;
    @NotNull(message = "Haftalık ders saati belirtilmelidir!")
    private Integer weeklyLessonHours;
    @NotNull(message = "Toplam ders saati belirtilmelidir!")
    private Integer totalLessonHours;
}
