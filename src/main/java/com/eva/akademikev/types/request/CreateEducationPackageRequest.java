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
public class CreateEducationPackageRequest {
    @NotNull(message = "Paket ismi girilmeli!")
    @NotBlank(message = "Paket ismi girilmeli!")
    private String packageName;
    @NotBlank(message = "Paket açıklaması girilmeli!")
    @NotNull(message = "Paket açıklaması girilmeli!")
    private String description;
    private Double price;
    private Integer quota;
    private Double discountPrice;
}
