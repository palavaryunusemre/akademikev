package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Exam;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetSubExamRequest {
    @NotNull(message = "Lütfen sınav seçiniz.")
    @EntityExists(entity = Exam.class,message = "Geçersiz sınav. Lütfen var olan bir sınav girin.")
    private int id;
}
