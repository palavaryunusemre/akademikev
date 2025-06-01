package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Meeting;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class MeetingCallbackRequest {
    @EntityExists(entity = Meeting.class, message = "Geçersiz toplantı")
    private Long id;
    private String callbackXml;

}
