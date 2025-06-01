package com.eva.akademikev.utilities.validation.abstracts;

import com.eva.akademikev.utilities.validation.concretes.UniqueClassNamesValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = UniqueClassNamesValidator.class)
public @interface UniqueClassNames {
    String message() default "Sınıf isimleri benzersiz olmalıdır";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}