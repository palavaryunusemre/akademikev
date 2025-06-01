package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Exam;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubExamRequest {
    @NotBlank(message = "Sınav adı boş bırakılamaz.")
    @NotNull(message = "Sınav adı boş bırakılamaz.")
    @Size(max = 20, message = "Sınav adı maksimum 20 karakter uzunluğunda olabilir.")
    private String name;

    @NotNull(message = "Üst sınav alanı boş bırakılamaz.")
    @EntityExists(entity = Exam.class, message = "Geçersiz sınav. Lütfen var olan bir sınav girin.")
    private int examId;
}
