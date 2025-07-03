package com.eva.akademikev.types.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UpdateEducationPackageClassesTimeRequest {
    @NotNull(message = "Güncellenecek zaman verisi seçilmedi!")
    private Long id;
    @NotNull(message = "Zaman verisi girilmedi!")
    private LocalDateTime time;
}
