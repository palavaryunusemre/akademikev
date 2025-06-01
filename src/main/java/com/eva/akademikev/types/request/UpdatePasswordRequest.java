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
public class UpdatePasswordRequest {
    @NotNull(message = "Kullanıcı bilgisi eksik.")
    @EntityExists(entity = User.class,message = "Geçersiz kullanıcı.")
    private UUID id;
    @NotNull(message = "Mevcut parolanızı giriniz.")
    @NotBlank(message = "Mevcut parolanızı giriniz.")
    private String password;
    @NotNull(message = "Yeni parolanızı giriniz.")
    @NotBlank(message = "Yeni parolanızı giriniz.")
    @Size(min = 8, max = 16, message = "Parola uzunluğu 8-16 karakter arasında olmalıdır")
    private String newPassword;
}
