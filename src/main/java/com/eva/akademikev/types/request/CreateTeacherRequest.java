package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.LessonExam;
import com.eva.akademikev.utilities.validation.abstracts.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CreateTeacherRequest {
    @NotBlank(message = "Email giriniz")
    @Size(max = 50, message = "E-mail uzunluğu en fazla 50 karakter olabilir")
    @Email(message = "Geçersiz e-mail formatı")
    @UniqueElements(message = "Bu öğretmen email adresi kullanılıyor.", fieldName = "email")
    private String email;

    @NotBlank(message = "Ad alanı boş bırakılamaz")
    @Size(max = 50, message = "Ad uzunluğu en fazla 50 karakter olabilir")
    private String firstName;

    @NotBlank(message = "Soyadı boş bırakılamaz")
    @Size(max = 50, message = "Soyadı uzunluğu en fazla 50 karakter olabilir")
    private String lastName;

    @NotBlank(message = "Parola boş bırakılamaz")
    @Size(min = 8, max = 16, message = "Parola uzunluğu 8-16 karakter arasında olmalıdır")
    private String password;

    @NotBlank(message = "Öğretmen adı boş bırakılamaz.")
    @Size(max = 20,message = "Öğretmen adı en fazla 20 karakterden oluşabilir.")
    @UniqueElements(message = "Bu öğretmen adı zaten kullanılıyor.", fieldName = "nickName")
    private String nickName;

    @TurkishPhoneNumber
    private String phoneNumber;

    @NotBlank(message = "Adres bilgisi giriniz.")
    @NotNull(message = "Adres bilgisi giriniz.")
    private String address;

    @ValidIdentityNumber(message = "Geçersiz T.C. Kimlik numarası.")
    private Long identityId;

    @NotNull(message = "Diploma giriniz.")
    @NotBlank(message = "Diploma giriniz")
    private String diploma;

    private MultipartFile profileImage;

    @NotNull(message = "Lütfen ders seçiniz.")
    @Size(min = 1, message = "En az bir ders seçmelisiniz.")
    @EntityExists(entity = LessonExam.class, message = "Lütfen geçerli bir ders seçiniz.")
    private List<Integer> lessonExamId;
}
