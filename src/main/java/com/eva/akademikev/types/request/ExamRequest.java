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
public class ExamRequest {
    @NotBlank(message = "Sınav adı boş bırakılamaz.")
    @NotNull(message = "Sınav adı boş bırakılamaz.")
    @Size(max = 20, message = "Sınav adı maksimum 20 karakter uzunuluğunda olabilir.")
    private String name;
}
