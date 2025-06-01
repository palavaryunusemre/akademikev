package com.eva.akademikev.types.request;

import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.utilities.validation.abstracts.ValidEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class SubscriptionRequest {
    @NotNull(message = "Abonelik adını giriniz.")
    @NotBlank(message = "Abonelik adını giriniz.")
    private String name;
    private String description;
    @ValidEnum(enumClass = ClassType.class, message = "Geçersiz sınıf tipi.")
    private String classType;
    @NotNull(message = "Fiyat bilgisi giriniz.")
    private Double price;
}
