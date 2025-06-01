package com.eva.akademikev.types.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class StudentGeneralScoresResponse {
    private Double overallSuccessRate;
    private Long generalRank;
    private Long usersCount;
    private Long testCount;
    private Long mockExamCount;
    private Long questionCount;
    private Long correctAnswer;
    private Long wrongAnswer;
    private Long blankAnswer;
}
