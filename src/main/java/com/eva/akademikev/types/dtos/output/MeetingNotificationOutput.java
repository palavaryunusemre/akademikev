package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MeetingNotificationOutput {
    private int tctId;
    private String className;
    private LocalDateTime date;
    private String email;
    private String firstName;
    private UUID userId;
}
