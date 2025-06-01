package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentIncompleteTestsOutput {
    private int testId;
    private String title;
    private String description;
    private String subject;
    private String nickName;
    private UUID teacherId;
    private int subjectId;
    private double percentageOfCompletion;
    private List<CorrectQuestionOutput> correctQuestionOutputs;
}
