package com.eva.akademikev.types.request;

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
public class CreateTeacherCouponRequest {
    @NotNull(message = "Üretilecek kupon sayısı belirtilmelidir!")
    private Integer count;
    @NotNull(message = "Öğretmen bilgisi eksik!")
    @NotBlank(message = "Öğretmen bilgisi eksik!")
    private UUID teacherId;
}
