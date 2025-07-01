package com.eva.akademikev.types.request;

import com.eva.akademikev.types.dtos.input.EducationPackageLessonTimeInput;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class EducationPackageClassesRequest {
    @NotNull(message = "Sınıf ismi belirtilmelidir!")
    @NotBlank(message = "Sınıf ismi belirtilmelidir!")
    private String name;
    @NotNull(message = "Eğitim paketi belirtilmelidir!")
    private Long educationPackageId;
    @NotNull(message = "Sınıf için kontenjan belirtilmelidir!")
    private Integer quota;
    @NotNull(message = "Derslerin kaç dakika olacağı belirtilmelidir!")
    private Integer lessonTime;
    @Valid
    private List<EducationPackageLessonTimeInput> educationPackageLessonTimeInputs;

}
