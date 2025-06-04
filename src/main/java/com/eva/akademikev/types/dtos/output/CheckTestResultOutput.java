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
public class CheckTestResultOutput {
    private Integer questionId;
    private Integer index;
    private CorrectOption correctOption;
    private String studentAnswer;
}
