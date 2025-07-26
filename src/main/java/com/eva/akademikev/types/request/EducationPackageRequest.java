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
public class EducationPackageRequest {
    private Long id;
    @NotNull(message = "Paket ismi girilmelidir!")
    @NotBlank(message = "Paket ismi girilmelidir!")
    private String packageName;
    @NotNull(message = "Paket açıklaması girilmelidir!")
    @NotBlank(message = "Paket açıklaması girilmelidir!")
    private String description;
    private Integer quota;
    private Double price;
    private Double discountPrice;
}
