package com.eva.akademikev.types.dtos.input;

import com.eva.akademikev.entities.concretes.SubExam;
import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import com.eva.akademikev.utilities.validation.abstracts.ValidEnum;
import com.eva.akademikev.utilities.validation.abstracts.ValidMonthlySchedule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ClassInput {
    @NotNull(message = "Sınıf ismi giriniz")
    @NotBlank(message = "Sınıf ismi giriniz")
    private String className;

    @NotNull(message = "Lütfen sınav seçiniz.")
    @EntityExists(entity = SubExam.class, message = "Lütfen geçerli bir sınav seçiniz.")
    private Integer subExamId;

    @ValidEnum(enumClass = ClassType.class, message = "Geçersiz sınıf tipi.")
    @NotNull(message = "Sınıf tipi seçiniz.")
    private String classType;

    @ValidMonthlySchedule
    private List<LocalDateTime> dates;
}
