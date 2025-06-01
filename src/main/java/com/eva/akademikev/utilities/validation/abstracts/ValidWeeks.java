package com.eva.akademikev.utilities.validation.abstracts;

import com.eva.akademikev.utilities.validation.concretes.WeeksValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = WeeksValidator.class)
public @interface ValidWeeks {
    String message() default "Dersler farklı haftalarda olmalıdır";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}