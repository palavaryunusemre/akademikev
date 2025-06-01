package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetAllTeacherOutput {
    private UUID teacherId;
    private String teacherName;
    private String pictureUrl;
    private List<String> examName;
    private int testCount;
    private int questionCount;
}
