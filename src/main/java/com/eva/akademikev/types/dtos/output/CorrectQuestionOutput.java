package com.eva.akademikev.types.dtos.output;

import com.eva.akademikev.enums.CorrectOption;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CorrectQuestionOutput {
    private int id;
    private int index;
    private CorrectOption correctOption;
    private CorrectOption studentAnswer;
}
