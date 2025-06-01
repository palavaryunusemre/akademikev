package com.eva.akademikev.utilities.validation.abstracts;

import com.eva.akademikev.utilities.validation.concretes.MonthlyClassScheduleValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = MonthlyClassScheduleValidator.class)
public @interface ValidMonthlySchedule {
    String message() default "Ders programı geçersiz";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}