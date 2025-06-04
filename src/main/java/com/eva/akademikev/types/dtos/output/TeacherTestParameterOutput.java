package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeacherTestParameterOutput {
    private int id;
    private String title;
    private boolean draft;
    private long questionCount;
    private String subject;
    private int subjectId;
    private boolean status;

}
