package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Exam;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRecommenExamIdRequest {
    @EntityExists(entity = User.class,message = "Geçersiz kullanıcı.")
    private UUID id;
    @EntityExists(entity = Exam.class, message = "Geçersiz sınav.")
    private int recommendedExamId;
}
