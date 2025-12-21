package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class GetCustomTestOutput {
    private Long id;
    private String testName;
    private Integer questionCount;
    private Integer correctAnswerCount;
    private Integer wrongAnswerCount;
    private Integer blankAnswerCount;
    private boolean status;
    private Integer examId;
    private String examName;
    private Integer subExamId;
    private String subExamName;
    private Integer lessonId;
    private String lessonName;
    private Date createdAt;
}
