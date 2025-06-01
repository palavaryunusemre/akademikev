package com.eva.akademikev.types.dtos.input;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateQuestionInput {
    @NotNull(message = "Sorunun doğru cevabını giriniz.")
    private String correctOption;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String optionE;
    private String question;
    @NotNull(message = "Soru indeksi boş olamaz.")
    private int index;
    private String typeA;
    private String typeB;
    private String typeC;
    private String typeD;
    private String typeE;
    private String questionType;
}
