package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecommendedTeacherOutput {
    private UUID teacherId;
    private String nickName;
    private String imgUrl;
    private List<String> lesson;
    private List<String> exams;
    private List<String> subExams;
}