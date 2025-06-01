package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.TeacherLesson;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetTeacherLessonSubjectRequest {
    @NotNull(message = "Lütfen ders seçiniz.")
    @EntityExists(entity = TeacherLesson.class, message = "Lütfen geçerli bir sınav seçiniz.")
    private int teacherLessonId;
}
