package com.eva.akademikev.types.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CreateBBBMeetingResponse {
    private String returnCode;
    private String meetingId;
    private String attendeePassword;
    private String moderatorPassword;
    private LocalDateTime createTime;
}
