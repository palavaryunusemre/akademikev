package com.eva.akademikev.types.request;

import com.eva.akademikev.utilities.validation.abstracts.TurkishPhoneNumber;
import com.eva.akademikev.utilities.validation.abstracts.UniqueElements;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignInRequest {
    @NotBlank(message = "E-mail adresi boş bırakılamaz")
    @Size(max = 50, message = "E-mail uzunluğu en fazla 50 karakter olabilir")
    @Email(message = "Geçersiz e-mail formatı")
    @UniqueElements(message = "Bu e-mail adresi kullanılmaktadır.",fieldName = "email")
    private String email;

    @NotBlank(message = "Ad alanı boş bırakılamaz")
    @Size(max = 50, message = "Ad uzunluğu en fazla 50 karakter olabilir")
    private String firstName;

    @NotBlank(message = "Soyadı boş bırakılamaz")
    @Size(max = 50, message = "Soyadı uzunluğu en fazla 50 karakter olabilir")
    private String lastName;

    @TurkishPhoneNumber
    private String phoneNumber;

    @NotBlank(message = "Adres giriniz.")
    @NotNull(message = "Adres giriniz.")
    private String address;

    @NotBlank(message = "Parola boş bırakılamaz")
    @Size(min = 8, max = 16, message = "Parola uzunluğu 8-16 karakter arasında olmalıdır")
    private String password;

    private String referenceCode;
}
