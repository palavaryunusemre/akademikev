package com.eva.akademikev.types.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class NewPasswordRequest {
    @Email(message = "Lütfen bir mail adresi giriniz.")
    @NotBlank(message = "Email adresi giriniz")
    @NotNull(message = "Email adresi giriniz")
    private String email;
    @NotNull(message = "Doğrulama kodunu giriniz")
    @NotBlank(message = "Doğrulama kodunu giriniz")
    private String code;
    @NotBlank(message = "Şifre boş olamaz")
    @Size(min = 6, message = "Şifre en az 6 karakter olmalıdır")
    private String password;

    @NotBlank(message = "Şifre tekrarı boş olamaz")
    private String rePassword;
}
