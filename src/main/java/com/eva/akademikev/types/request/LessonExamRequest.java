package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Lesson;
import com.eva.akademikev.entities.concretes.SubExam;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LessonExamRequest {
    @NotNull(message = "Lütfen ders seçiniz.")
    @EntityExists(entity = Lesson.class,message = "Lütfen geçerli bir ders seçiniz.")
    private int lessonId;
    @NotNull(message = "Lütfen sınav seçiniz.")
    @EntityExists(entity = SubExam.class,message = "Lütfen geçerli bir sınav seçiniz.")
    private int subExamId;
}
