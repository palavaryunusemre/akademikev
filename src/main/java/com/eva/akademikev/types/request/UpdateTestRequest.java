package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.TeacherLessonSubject;
import com.eva.akademikev.entities.concretes.Test;
import com.eva.akademikev.types.dtos.input.CreateQuestionInput;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateTestRequest {
    @EntityExists(entity = Test.class, message = "Lütfen geçerli bir test seçiniz.")
    private int id;
    @NotNull(message = "Lütfen konu seçiniz.")
    @EntityExists(entity = TeacherLessonSubject.class, message = "Lütfen geçerli bir konu seçiniz.")
    private int subjectId;

    @NotNull(message = "Lütfen test başlığı giriniz.")
    @Size(max = 50, message = "Test başlığı 50 karakterden uzun olamaz.")
    private String title;

    private String description;

    private boolean draft;

    private List<CreateQuestionInput> questions;
}
