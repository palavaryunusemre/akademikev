package com.eva.akademikev.types.request;

import com.eva.akademikev.utilities.validation.abstracts.TurkishPhoneNumber;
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
public class TeacherRecourseRequest {
    @NotNull(message = "Email bilgisi eksik.")
    @NotBlank(message = "Email bilgisi eksik.")
    @Email(message = "Email formatını kontrol ediniz.")
    private String email;
    @NotBlank(message = "Adınızı giriniz.")
    @NotNull(message = "Adınızı giriniz.")
    private String firstName;
    @NotBlank(message = "Soyadı giriniz.")
    @NotNull(message = "Soyadı giriniz.")
    private String lastName;
    @TurkishPhoneNumber
    private String phoneNumber;
}
