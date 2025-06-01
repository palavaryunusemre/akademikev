package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Classes;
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
public class UpdateClassNameRequest {
    @NotNull(message = "Sınıf seçilmedi.")
    @EntityExists(entity = Classes.class, message = "Sınıf bulunamadı.")
    private int id;
    @NotNull(message = "Sınıf ismi boş bırakılamaz.")
    @NotBlank(message = "Sınıf ismi boş bırakılamaz.")
    private String name;
}
