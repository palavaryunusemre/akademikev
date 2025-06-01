package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Test;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.types.dtos.input.StudentQuestionsInput;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentTestRequest {
    @NotNull(message = "Geçersiz kullancı.")
    @EntityExists(entity = User.class,message = "Geçersiz kullanıcı.")
    private UUID studentId;
    @NotNull(message = "Geçersiz test.")
    @EntityExists(entity = Test.class, message = "Geçersiz test.")
    private int testId;
    private List<StudentQuestionsInput> answers;
}
