package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.TeacherClassTimes;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateMeetingRequest {
    @EntityExists(entity = User.class, message = "Geçersiz kullanıcı.")
    private UUID teacherId;
    @EntityExists(entity = TeacherClassTimes.class,message = "Geçersiz sınıf")
    private int classTimeId;
}
