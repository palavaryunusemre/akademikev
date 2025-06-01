package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.ReferenceCode;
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
public class DeleteReferenceRequest {
    @NotNull(message = "Referans seçiniz.")
    @EntityExists(entity = ReferenceCode.class, message = "Geçersiz referans")
    private int id;
}
