package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.MockExam;
import com.eva.akademikev.entities.concretes.SubExam;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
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
public class MockExamUpdateRequest {
    @NotNull(message = "Deneme sınavı seçilmedi.")
    @EntityExists(entity = MockExam.class, message = "Geçersiz denem sınavı")
    private UUID id;
    @NotNull(message = "Deneme sınavı ismi zorunludur.")
    @NotBlank(message = "Deneme sınavı ismi zorunludur.")
    private String name;
    @NotNull(message = "Sınav seviyesi zorunludur.")
    private String difficulty;
    private String targetArea;
    @NotNull(message = "Deneme sınavı süresi zorunludur.")
    private Long duration;
    @NotNull(message = "Fiyat zorunludur.")
    private Double price;
    @NotNull(message = "Sınav seçilmedi.")
    @EntityExists(entity = SubExam.class,message = "Geçersiz alt sınav seçimi.")
    private int subExamId;
}
