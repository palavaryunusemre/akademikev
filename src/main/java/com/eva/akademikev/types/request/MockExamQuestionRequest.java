package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.MockExamQuestion;
import com.eva.akademikev.enums.CorrectOption;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import com.eva.akademikev.utilities.validation.abstracts.ValidEnum;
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
public class MockExamQuestionRequest {
    @NotNull(message = "Soru seçilmedi.")
    @EntityExists(entity = MockExamQuestion.class,message = "Geçersiz soru.")
    private Long id;
    @NotNull(message = "Soru alanı boş bırakılamaz.")
    @NotBlank(message = "Soru alanı boş bırakılamaz.")
    private String question;
    @NotNull(message = "A şıkkı boş bırakılamaz.")
    @NotBlank(message = "A şıkkı boş bırakılamaz.")
    private String optionA;
    @NotNull(message = "B şıkkı boş bırakılamaz.")
    @NotBlank(message = "B şıkkı boş bırakılamaz.")
    private String optionB;
    @NotNull(message = "C şıkkı boş bırakılamaz.")
    @NotBlank(message = "C şıkkı boş bırakılamaz.")
    private String optionC;
    @NotNull(message = "D şıkkı boş bırakılamaz.")
    @NotBlank(message = "D şıkkı boş bırakılamaz.")
    private String optionD;
    private String optionE;
    @ValidEnum(enumClass = CorrectOption.class,message = "Geçersiz şık.")
    private String correctOption;
    @NotNull(message = "Açıklama boş bırakılamaz.")
    @NotBlank(message = "Açıklama boş bırakılamaz.")
    private String explanation;
    @NotNull(message = "Ders boş bırakılamaz.")
    @NotBlank(message = "Ders boş bırakılamaz.")
    private String lesson;
    @NotNull(message = "Konu boş bırakılamaz.")
    @NotBlank(message = "Konu boş bırakılamaz.")
    private String subjects;
}
