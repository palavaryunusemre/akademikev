package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.SubscriptionType;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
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
public class UpdateSubscriptionTypeRequest {
    @NotNull(message = "Abonelik tipi zorunludur.")
    @EntityExists(entity = SubscriptionType.class,message = "Geçersiz abonelik tipi.")
    private int id;
    @NotNull(message = "Abonelik adını giriniz.")
    @NotBlank(message = "Abonelik adını giriniz.")
    private String name;
    @NotNull(message = "Abonelik açıklaması giriniz.")
    @NotBlank(message = "Abonelik açıklaması giriniz.")
    private String description;
    @NotNull(message = "Fiyat bilgisi giriniz.")
    private Double price;
}
