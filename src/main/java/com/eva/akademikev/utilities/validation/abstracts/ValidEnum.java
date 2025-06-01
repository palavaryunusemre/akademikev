package com.eva.akademikev.utilities.validation.abstracts;

import com.eva.akademikev.utilities.validation.concretes.EnumValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = EnumValidator.class)
public @interface ValidEnum {
    Class<? extends Enum<?>> enumClass();
    String message() default "Geçersiz enum değeri";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
