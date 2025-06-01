package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.Email;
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
public class UpdateTeacherRequest {
    @NotNull(message = "Geçersiz kullanıcı.")
    @EntityExists(entity = User.class,message = "Geçersiz kullanıcı.")
    private UUID id;
    @NotBlank(message = "Email giriniz")
    @NotNull(message = "Email giriniz")
    @Size(max = 50, message = "E-mail uzunluğu en fazla 50 karakter olabilir")
    @Email(message = "Geçersiz e-mail formatı")
    private String email;
    @NotBlank(message = "Ad alanı boş bırakılamaz")
    @NotNull(message = "Ad alanı boş bırakılamaz")
    @Size(max = 50, message = "Ad uzunluğu en fazla 50 karakter olabilir")
    private String firstName;
    @NotBlank(message = "Soyadı boş bırakılamaz")
    @NotNull(message = "Soyadı boş bırakılamaz")
    @Size(max = 50, message = "Soyadı uzunluğu en fazla 50 karakter olabilir")
    private String lastName;
    @NotBlank(message = "Adres bilgisi giriniz.")
    @NotNull(message = "Adres bilgisi giriniz.")
    private String address;
    @NotBlank(message = "Öğretmen adı boş bırakılamaz.")
    @NotNull(message = "Öğretmen adı boş bırakılamaz.")
    @Size(max = 20,message = "Öğretmen adı en fazla 20 karakterden oluşabilir.")
    private String nickName;
}
