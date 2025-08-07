package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class MeetingRecordOutput {
    private Long id;
    private String meetingName;
    private Long duration;
    private String lessonName;
    private String examName;
    private String teacherName;
    private String className;
    private LocalDateTime meetingTime;
}
