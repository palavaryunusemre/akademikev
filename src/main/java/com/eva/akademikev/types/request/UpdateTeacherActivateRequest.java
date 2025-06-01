package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UpdateTeacherActivateRequest {
    @NotNull(message = "Öğretmen seçilmedi.")
    @EntityExists(entity = User.class, message = "Geçersiz öğretmen.")
    private UUID id;
    private  boolean status;
}
