package com.eva.akademikev.types.request;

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
public class GetTeacherTestRequest {
    @NotNull(message = "Kullanıcı zorunludur.")
    @EntityExists(entity = User.class, message = "Lütfen geçerli bir kullanıcı seçiniz.")
    private UUID id;
    private boolean draft;
}
