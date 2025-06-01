package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Contract;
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
public class UpdateContractRequest {
    @NotNull(message = "Sözleşme seçiniz!")
    @EntityExists(entity = Contract.class, message = "Geçersiz sözleşme!")
    private Integer id;
    @NotNull(message = "Sözleşme ismi boş bırakılamaz.")
    @NotBlank(message = "Sözleşme ismi boş bırakılamaz.")
    private String name;
    @NotBlank(message = "Sözleşme boş bırakılamaz.")
    @NotNull(message = "Sözleşme boş bırakılamaz.")
    private String contract;
    @NotBlank(message = "Sözleşme kodu boş bırakılamaz.")
    @NotNull(message = "Sözleşme kodu boş bırakılamaz.")
    private String code;
}
