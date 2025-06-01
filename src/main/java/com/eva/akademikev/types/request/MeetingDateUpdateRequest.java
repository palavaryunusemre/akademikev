package com.eva.akademikev.types.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class MeetingDateUpdateRequest {
    private String className;
    private LocalDateTime oldDate;
    private LocalDateTime newDate;
    private String email;
    private String userName;
}
