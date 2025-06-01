package com.eva.akademikev.types.request;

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
public class ReferenceRequest {
    @NotNull(message = "Şirket ismi boş bırakılamaz.")
    @NotBlank(message = "Şirket ismi boş bırakılamaz.")
    private String companyName;
    @NotNull(message = "Referans kodu boş bırakılamaz.")
    @NotBlank(message = "Referans kodu boş bırakılamaz.")
    private String code;
}
