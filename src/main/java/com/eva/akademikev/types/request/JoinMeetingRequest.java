package com.eva.akademikev.types.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class JoinMeetingRequest {
    private String meetingId;
    private UUID userId;
    private String fullName;
    private String password;
}
