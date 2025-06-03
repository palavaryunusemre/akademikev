package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class StudentSubscriptions {
    private int id;
    private  UUID teacherId;
    private String nickName;
    private String subscriptionName;
    private String subscriptionDescription;
    private String durationDays;
    private String imgUrl;
    private LocalDateTime startTime;
    private LocalDateTime endDate;
    private String className;
    private String subExamName;
    private String lessonName;
    private List<StudentMeetingTimeOutput> studentMeetingTimeOutputList;
}
