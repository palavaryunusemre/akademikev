package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.LessonExam;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class GenerateCustomTestRequest {
    @NotNull(message = "Ders belirtiniz.")
    @EntityExists(entity = LessonExam.class, message = "Geçersiz ders bilgisi.")
    private int lessonExamId;
    @NotNull(message = "Soru sayısı belirtilmelidir!")
    private int questionCount;
}
