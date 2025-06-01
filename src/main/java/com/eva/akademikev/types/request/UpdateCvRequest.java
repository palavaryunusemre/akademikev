package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.TeacherCv;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UpdateCvRequest {
    @NotNull(message = "Özgeçmiş seçilmelidir.")
    @EntityExists(entity = TeacherCv.class, message = "Geçersiz özgeçmiş")
    private Integer id;
    @NotBlank(message = "Özgeçmiş boş bırakılamaz.")
    @NotNull(message = "Özgeçmiş boş bırakılamaz.")
    private String text;
}
