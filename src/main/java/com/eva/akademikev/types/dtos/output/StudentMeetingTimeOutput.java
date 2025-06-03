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
public class StudentMeetingTimeOutput {
    private int id;
    private LocalDateTime time;
    private boolean meetingStatus;
    private Integer meetingId;
}
