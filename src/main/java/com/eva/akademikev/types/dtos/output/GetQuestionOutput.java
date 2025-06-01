package com.eva.akademikev.types.dtos.output;

import com.eva.akademikev.enums.CorrectOption;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetQuestionOutput {
    private int id;
    private String question;
    private CorrectOption correctOption;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String optionE;
    private String typeA;
    private String typeB;
    private String typeC;
    private String typeD;
    private String typeE;
    private String questionType;
    private int index;
}
