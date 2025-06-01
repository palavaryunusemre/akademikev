package com.eva.akademikev.types.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CreateBBBMeetingRequest {
    private String meetingName;
    private String meetingId;
    private String moderatorPw;
    private String attendeePw;
    private boolean recordable;
    private String welcomeMessage;
    private Long duration;
    private String maxParticipants;
}
