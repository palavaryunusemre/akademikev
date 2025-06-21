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
public class AddCartRequest {
    @NotNull(message = "Kullanıcı seçilmedi.")
    @EntityExists(entity = User.class, message = "Geçersiz kullanıcı.")
    private UUID studentId;
    private Integer classId;
    private UUID mockExamId;
    private Long educationPackageId;
    private String notes;
}
