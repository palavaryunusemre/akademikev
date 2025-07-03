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
public class UpdateEducationPackageClassesRequest {
    @NotNull(message = "Düzenlenecek sınıf seçilmedi!")
    private Long id;
    @NotNull(message = "Sınıf ismi belirtilmelidir!")
    @NotBlank(message = "Sınıf ismi belirtilmelidir!")
    private String name;
    @NotNull(message = "Sınıf için kontenjan belirtilmelidir!")
    private Integer quota;
    @NotNull(message = "Derslerin kaç dakika olacağı belirtilmelidir!")
    private Integer lessonTime;
}
