package com.eva.akademikev.utilities.validation.abstracts;

import com.eva.akademikev.utilities.validation.concretes.IbanValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = IbanValidator.class)
@Target({ElementType.FIELD,ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidIban {
    String message() default "Geçersiz Iban";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
