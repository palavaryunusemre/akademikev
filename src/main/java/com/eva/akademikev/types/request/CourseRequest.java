package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Exam;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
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
public class CourseRequest {
    @NotNull(message = "Sınav seçiniz.")
    @EntityExists(entity = Exam.class,message = "Geçersiz sınav.")
    private int examId;
    @NotNull(message = "Not bırakmak zorundasınız.")
    @NotBlank(message = "Not bırakmak zorundasınız.")
    @Size(min=20,max = 250,message = "Notunuz, minimum 20 ve maksimum 250 karakter olmalıdır.")
    private String notes;
}
