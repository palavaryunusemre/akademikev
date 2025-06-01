package com.eva.akademikev.types.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class MeetingResponse {
    private Long id;
    private String meetingId;
    private String meetingName;
    private String joinUrl;
}
