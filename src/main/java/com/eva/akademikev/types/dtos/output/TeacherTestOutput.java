package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeacherTestOutput {
    private long testCount;
    private String nickName;
    private Boolean subscription;
    private Set<String> examNames;
    private List<TeacherTestParameterOutput> tests;
}

