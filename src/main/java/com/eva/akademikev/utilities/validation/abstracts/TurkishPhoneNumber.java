package com.eva.akademikev.utilities.validation.abstracts;

import com.eva.akademikev.utilities.validation.concretes.TurkishPhoneNumberValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = TurkishPhoneNumberValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface TurkishPhoneNumber {
    String message() default "Geçersiz telefon numarası formatı. Geçerli format 5XX XXX XX XX şeklindedir.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
