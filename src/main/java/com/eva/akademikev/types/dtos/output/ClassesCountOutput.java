package com.eva.akademikev.types.dtos.output;

import com.eva.akademikev.enums.ClassType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ClassesCountOutput {
    private int id;
    private ClassType classType;
    private List<Date> lessonDates;
    private int lessonId;
    private String lessonName;
    private int examId;
    private String examName;
}
