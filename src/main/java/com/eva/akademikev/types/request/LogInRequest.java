package com.eva.akademikev.types.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LogInRequest {
    @NotBlank(message = "E-mail adresi boş değer olamaz")
    @NotNull(message = "E-mail adresi boş değer olamaz")
    @Email(message = "Geçersiz e-mail formatı")
    private String email;
    @NotBlank(message = "Parola boş değer olamaz")
    @NotNull(message = "Parola boş değer olamaz")
    private String password;
}
