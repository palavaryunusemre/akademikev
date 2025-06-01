package com.eva.akademikev.types.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class EmailRequest {
    @Email(message = "Lütfen bir mail adresi giriniz.")
    @NotBlank(message = "Email adresi giriniz")
    @NotNull(message = "Email adresi giriniz")
    private String email;
}
