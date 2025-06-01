package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.TeacherLessonSubject;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UpdateSubjectRequest {
    @EntityExists(entity = TeacherLessonSubject.class, message = "Geçersiz konu!")
    private int id;
    @NotNull(message = "Konu ismi girilmelidir!")
    @NotBlank(message = "Konu ismi girilmelidir!")
    @Size(max = 50, message = "Konu ismi 50 karakterden fazla olamaz!")
    private String name;
}
