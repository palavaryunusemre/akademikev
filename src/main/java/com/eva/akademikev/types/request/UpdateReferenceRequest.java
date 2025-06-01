package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.ReferenceCode;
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
public class UpdateReferenceRequest {
    @EntityExists(entity = ReferenceCode.class,message = "Geçersiz referans seçimi.")
    private int id;
    @NotBlank(message = "Şirket ismi giriniz.")
    @NotNull(message = "Şirket ismi giriniz.")
    private String companyName;
    @NotBlank(message = "Kod giriniz.")
    @NotNull(message = "Kod giriniz.")
    private String code;
}
