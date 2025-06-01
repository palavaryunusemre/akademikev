package com.eva.akademikev.types.dtos.input;

import com.eva.akademikev.entities.concretes.MockExamQuestion;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class StudentMockExamQuestionInput {
    @NotNull(message = "Geçersiz soru")
    @EntityExists(entity = MockExamQuestion.class,message = "Geçersiz soru.")
    private Long questionId;
    @NotNull(message = "Geçersiz cevap.")
    private String answer;
}
