package com.eva.akademikev.types.dtos.input;


import com.eva.akademikev.entities.concretes.Question;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentQuestionsInput {
    @NotNull(message = "Geçersiz soru")
    @EntityExists(entity = Question.class,message = "Geçersiz soru.")
    private Integer questionId;
    @NotNull(message = "Geçersiz cevap.")
    private String answer;

}
