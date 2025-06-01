package com.eva.akademikev.types.response;

import com.eva.akademikev.enums.ExamPointEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class StudentPerformanceResponse {
    private Long studentMockExamId;
    private String examName;
    private ExamPointEnum examPointEnum;
    private int correctCount;
    private int incorrectCount;
    private int blankCount;
    private double netScore;
    private double scaledScore;
    private int rank;
    private int totalParticipants;
}
