package com.eva.akademikev.types.dtos.input;

import com.eva.akademikev.types.request.EducationPackageLessonRequest;
import jakarta.validation.Valid;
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
public class EducationPackageLessonInputs {
    @NotNull(message = "Eğitim paketi seçilmelidir!")
    private Long educationPackageId;
    @Valid
    private List<EducationPackageLessonRequest> educationPackageLessonRequests;
}
