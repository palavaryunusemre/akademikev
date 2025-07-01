package com.eva.akademikev.types.dtos.input;

import com.eva.akademikev.utilities.validation.abstracts.ValidMonthlySchedule;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class EducationPackageLessonTimeInput {
    @ValidMonthlySchedule
    private LocalDateTime time;
    @NotNull(message = "Eğitim saati için ders belirtilmelidir!")
    private Long educationPackageLessonId;
}
