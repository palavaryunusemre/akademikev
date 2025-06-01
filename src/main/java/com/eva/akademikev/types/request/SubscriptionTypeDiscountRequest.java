package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Discount;
import com.eva.akademikev.entities.concretes.SubscriptionType;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class SubscriptionTypeDiscountRequest {
    @NotNull(message = "Abonelik tipi seçilmelidir.")
    @EntityExists(entity = SubscriptionType.class,message = "Geçersiz abonelik tipi.")
    private Integer subscriptionTypeId;
    @NotNull(message = "İndirim seçilmelidir.")
    @EntityExists(entity = Discount.class, message = "Geçersiz indirim.")
    private Long discountId;
}
