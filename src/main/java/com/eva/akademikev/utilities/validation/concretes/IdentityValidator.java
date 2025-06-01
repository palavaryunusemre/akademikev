package com.eva.akademikev.utilities.validation.concretes;

import com.eva.akademikev.utilities.validation.abstracts.ValidIdentityNumber;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IdentityValidator implements ConstraintValidator<ValidIdentityNumber, Long> {
    @Override
    public void initialize(ValidIdentityNumber constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }
    @Override
    public boolean isValid(Long value, ConstraintValidatorContext constraintValidatorContext) {
        if (value == null) {
            return false;
        }

        String tcNo = String.valueOf(value);

        // 1. 11 haneli olma kontrolü
        if (tcNo.length() != 11) {
            return false;
        }
        // 3. İlk rakam 0 olamaz
        if (tcNo.charAt(0) == '0') {
            return false;
        }
        try {
            int[] digits = tcNo.chars()
                    .map(Character::getNumericValue)
                    .toArray();

            // 4. 10. basamak kontrolü
            int sumOdd = digits[0] + digits[2] + digits[4] + digits[6] + digits[8];
            int sumEven = digits[1] + digits[3] + digits[5] + digits[7];
            int digit10 = (sumOdd * 7 - sumEven) % 10;

            if (digit10 != digits[9]) {
                return false;
            }

            // 5. 11. basamak kontrolü
            int sum = 0;
            for (int i = 0; i < 10; i++) {
                sum += digits[i];
            }
            int digit11 = sum % 10;

            return digit11 == digits[10];

        } catch (Exception e) {
            return false;
        }
    }
}
