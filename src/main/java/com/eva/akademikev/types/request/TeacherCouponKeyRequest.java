package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class TeacherCouponKeyRequest {
    @NotNull(message = "Geçersiz öğretmen bilgisi!")
    @EntityExists(entity = User.class,message = "Geçersiz öğretmen bilgisi!")
    private UUID teacherId;
    @NotNull(message = "Kupon anahtar bilgisi eksik!")
    @NotBlank(message = "Kupon anahtar bilgisi eksik")
    @Size(min = 5, max = 5,message = "Key uzunluğu 5 karakter olmalıdır!")
    private String key;
}
