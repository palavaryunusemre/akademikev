package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.TeacherLesson;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateTeacherLessonSubjectRequest {
    @NotNull(message = "Konu boş bırakılamaz.")
    @NotBlank(message = "Konu boş bırakılamaz.")
    @Size(max = 50, message = "Konu maksimum 50 karakter uzunluğunda olabilir.")
    private String name;
    @EntityExists(entity = TeacherLesson.class,message = "Lütfen geçerli bir ders seçiniz.")
    private int teacherLessonId;
}
