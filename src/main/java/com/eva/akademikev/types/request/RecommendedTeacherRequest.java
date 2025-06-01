package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Exam;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendedTeacherRequest {
    @NotNull(message = "Geçersiz sınav.")
    @EntityExists(entity = Exam.class, message = "Geçersiz sınav.")
    private int id;
}
