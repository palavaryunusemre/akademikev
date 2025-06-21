package com.eva.akademikev.types.dtos.input;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProductInput {
    private Integer classes;
    private UUID mockExam;
    private Long educationPackage;
    private String notes;
}
