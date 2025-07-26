package com.eva.akademikev.types.dtos.output;

import com.eva.akademikev.enums.ProductStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class EducationPackageOutput {
    private Long id;
    private String packageName;
    private String description;
    private Double price;
    private Integer quota;
    private ProductStatusEnum productStatus;
    private Integer studentCount;
    private Double discountPrice;
}
