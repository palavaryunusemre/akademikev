package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Test;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentGetTestRequest {
    @NotNull(message = "Test seçiniz.")
    @EntityExists(entity = Test.class,message = "Geçersiz test.")
    private int testId;
    @NotNull
    @EntityExists(entity = User.class,message = "Geçersiz öğrenci.")
    private UUID studentId;
}
