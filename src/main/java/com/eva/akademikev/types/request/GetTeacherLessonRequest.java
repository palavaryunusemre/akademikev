package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetTeacherLessonRequest {
    @NotNull(message = "Öğretmen seçiniz.")
    @EntityExists(entity = User.class, message = "Lütfen geçerli bir öğretmen seçiniz.")
    private UUID id;
}
