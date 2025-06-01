package com.eva.akademikev.types.request;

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
public class CreateDiscountRequest {
    @NotNull(message = "İndirim açıklaması boş bırakılamaz.")
    @NotBlank(message = "İndirim açıklaması boş bırakılamaz.")
    private String text;
    @NotNull(message = "İndirim oranını % olarak giriniz.")
    private double proportion;
}
