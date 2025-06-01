package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.TeacherClassTimes;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UpdateLessonTimeRequest {
    @NotNull(message = "Kullanıcı bulunamadı.")
    @EntityExists(entity = User.class)
    private UUID teacherId;
    @NotNull(message = "Ders boş bırakılamaz.")
    @EntityExists(entity = TeacherClassTimes.class,message = "Ders saati bulunamadı.")
    private int timeId;
    @NotNull(message = "Lütfen yeni ders tarihini giriniz.")
    private LocalDateTime date;

}
