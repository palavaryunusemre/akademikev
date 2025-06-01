package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Meeting;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ReJoinMeetingRequest {
    @EntityExists(entity = User.class, message = "Geçersiz kullanıcı.")
    private UUID userId;
    @EntityExists(entity = Meeting.class, message = "Geçersiz toplantı.")
    private Long meetingId;

}
