package com.eva.akademikev.types.dtos.input;

import com.eva.akademikev.entities.concretes.LessonExam;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class AddLessonInput {
    @NotNull(message = "Öğretmen seçiniz.")
    @EntityExists(entity = User.class, message = "Geçersiz öğretmen.")
    private UUID teacherId;
    @Size(min = 1, message = "En az bir sınav seçilmelidir.")
    @EntityExists(entity = LessonExam.class, message = "Geçersiz sınav.")
    private List<Integer> lessonIds;
}
