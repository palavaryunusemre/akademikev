package com.eva.akademikev.types.dtos.jsonOutput;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class MockExamQuestionOutput {
    @JsonProperty("questionText")
    private String questionText;
    @JsonProperty("optionA")
    private String optionA;
    @JsonProperty("optionB")
    private String optionB;
    @JsonProperty("optionC")
    private String optionC;
    @JsonProperty("optionD")
    private String optionD;
    @JsonProperty("optionE")
    private String optionE;
    @JsonProperty("correctAnswer")
    private String correctAnswer;
    @JsonProperty("explanation")
    private String explanation;
    @JsonProperty("lesson")
    private String lesson;
    @JsonProperty("subjects")
    private String subjects;
}
