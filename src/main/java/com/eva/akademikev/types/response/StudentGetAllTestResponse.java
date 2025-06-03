package com.eva.akademikev.types.response;

import com.eva.akademikev.types.dtos.output.TeacherTestParameterOutput;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class StudentGetAllTestResponse {
    private UUID teacherId;
    private long testCount;
    private String nickName;
    private String lessonName;
}
