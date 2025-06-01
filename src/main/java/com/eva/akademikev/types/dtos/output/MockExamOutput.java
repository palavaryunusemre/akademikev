package com.eva.akademikev.types.dtos.output;

import com.eva.akademikev.enums.ProductStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class MockExamOutput {
    private UUID id;
    private String name;
    private String difficulty;
    private String targetArea;
    private Boolean status;
    private Long questionCount;
    private Long duration;
    private ProductStatusEnum productStatus;
    private Double price;
    private Boolean newSubscription;
}
