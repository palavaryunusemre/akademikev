package com.eva.akademikev.types.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class TeacherSearchRequest {
    private String nickName;
    private Integer examId;
    private Integer lessonId;
    @Builder.Default
    private int page = 0;
    @Builder.Default
    private int size = 100;
}
