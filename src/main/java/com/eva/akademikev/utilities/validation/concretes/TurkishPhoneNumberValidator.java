package com.eva.akademikev.utilities.validation.concretes;

import com.eva.akademikev.utilities.validation.abstracts.TurkishPhoneNumber;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TurkishPhoneNumberValidator implements ConstraintValidator<TurkishPhoneNumber, String> {

    @Override
    public void initialize(TurkishPhoneNumber constraintAnnotation) {}

    @Override
    public boolean isValid(String phoneNumber, ConstraintValidatorContext context) {
        if (phoneNumber == null) {
            return false;
        }
        if (phoneNumber.length() == 13) {
            return phoneNumber.startsWith("+90");
        }
        return false;
    }
}