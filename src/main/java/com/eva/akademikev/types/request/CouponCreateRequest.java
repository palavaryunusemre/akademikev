package com.eva.akademikev.types.request;

import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import com.eva.akademikev.utilities.validation.abstracts.ValidEnum;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CouponCreateRequest {
    @NotNull(message = "Üretilecek kupon sayısı belirtilmelidir!")
    private Integer count;
    @ValidEnum(enumClass = ClassType.class, message = "Geçersiz sınıf tipi!")
    private String classType;
}
