package com.eva.akademikev.types.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LessonRequest {
    @NotBlank(message = "Ders adı giriniz.")
    @NotNull(message = "Ders adı giriniz.")
    @Size(max = 200, message = "Ders adı maksimum 200 karakter uzunuluğunda olabilir.")
    private String name;
}
