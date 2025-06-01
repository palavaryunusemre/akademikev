package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.types.dtos.input.ProductInput;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentSubcriptionRequest {
    @NotNull(message = "Geçersiz öğrenci.")
    @EntityExists(entity = User.class, message = "Geçersiz öğrenci.")
    private UUID studentId;
    @Valid
    private List<ProductInput> productInputs;
    @NotNull(message = "Geçersiz IP adresi")
    @NotBlank(message = "Geçersiz IP adresi")
    private String ipAddress;
}