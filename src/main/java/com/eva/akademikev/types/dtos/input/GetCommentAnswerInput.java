package com.eva.akademikev.types.dtos.input;

import com.eva.akademikev.entities.concretes.Test;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetCommentAnswerInput {
    @NotNull(message = "Geçersiz test.")
    @EntityExists(entity = Test.class,message = "Geçersiz test.")
    private int id;
}
