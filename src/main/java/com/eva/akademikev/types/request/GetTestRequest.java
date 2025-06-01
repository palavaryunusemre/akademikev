package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Test;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetTestRequest {
    @EntityExists(entity = Test.class, message = "Geçerli bir test seçiniz.")
    private int id;
}
