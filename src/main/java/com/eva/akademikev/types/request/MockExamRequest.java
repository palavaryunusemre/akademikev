package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.SubExam;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class MockExamRequest {
    @NotNull(message = "Sınav belirtiniz.")
    @EntityExists(entity = SubExam.class, message = "Geçersiz sınav.")
    private int id;
    private String academicTrackType;
    @NotNull(message = "Dosya girilmeli.")
    private MultipartFile file;
    @NotNull(message = "Deneme süresini dakika olarak belirtiniz.")
    private Long duration;
    @NotNull(message = "Deneme sınavı için fiyat girilmelidir.")
    private Double price;
}
