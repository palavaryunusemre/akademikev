package com.eva.akademikev.types.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class AssignStudentToClassesRequest {
    @NotNull(message = "Sınıf seçilmedi!")
    private Long classesId;
    @NotNull(message = "Sınıfa kaydı yapılacak öğrenci sayısı belirtilmedi!")
    @Min(value = 1,message = "Öğrenci sayısı minimum 1 olmalıdır!")
    private Integer studentCount;
}
