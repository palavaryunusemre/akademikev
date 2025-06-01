package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotBlank;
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
public class CreateCvRequest {
    @NotNull(message = "Kullanıcı seçilmeli.")
    @EntityExists(entity = User.class, message = "Geçersiz kullanıcı.")
    private UUID id;
    @NotNull(message = "Özgeçmiş boş bırakılamaz.")
    @NotBlank(message = "Özgeçmiş boş bırakılamaz.")
    private String text;
}
