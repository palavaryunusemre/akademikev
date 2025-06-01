package com.eva.akademikev.utilities.validation.abstracts;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import org.hibernate.validator.internal.constraintvalidators.hv.CodePointLengthValidator;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = CodePointLengthValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface CollectionEntityExists {
    String message() default "One or more invalid IDs";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    Class<?> entity();
}
