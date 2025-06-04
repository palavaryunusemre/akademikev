package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class AllTestScoresOutput {
    private Integer testId;
    private String title;
    private String description;
    private String nickName;
    private String subject;
    private Double successRate;
}
