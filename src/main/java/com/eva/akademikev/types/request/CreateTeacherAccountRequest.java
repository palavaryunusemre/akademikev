package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.LessonExam;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import com.eva.akademikev.utilities.validation.abstracts.UniqueElements;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateTeacherAccountRequest {
    @EntityExists(entity = User.class,message = "Kullanıcı yok")
    private UUID id;

    @NotBlank(message = "Öğretmen adı boş bırakılamaz.")
    @Size(max = 20,message = "Öğretmen adı en fazla 20 karakterden oluşabilir.")
    @UniqueElements(message = "Bu öğretmen adı zaten kullanılıyor.", fieldName = "nickName")
    private String nickName;

    @Size(min=11,max = 11,message = "Telefon numarasını 11 hane olacak şekilde giriniz.")
    @NotBlank(message = "Telefon numarası boş bırakılamaz.")
    @UniqueElements(message = "Bu telefon numarası zaten kayıtlı.", fieldName = "phoneNumber")
    private String phoneNumber;

    private String pictureUrl;

    private String diploma;

    @NotNull(message = "Lütfen ders seçiniz.")
    @EntityExists(entity = LessonExam.class, message = "Lütfen geçerli bir ders seçiniz.")
    private List<Integer> lessonExamId;
}
