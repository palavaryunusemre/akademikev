package com.eva.akademikev.utilities.validation.concretes;

import com.eva.akademikev.dataAccess.abstracts.UserDao;
import com.eva.akademikev.utilities.validation.abstracts.UniqueElements;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UniqueElementsValidator implements ConstraintValidator<UniqueElements,String> {
    private final UserDao userDao;
    private String fieldName;
    @Override
    public void initialize(UniqueElements constraintAnnotation) {
        this.fieldName = constraintAnnotation.fieldName();
    }

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if (s == null) return true;

        return switch (fieldName) {
            case "email" -> !userDao.findByEmail(s).isPresent();
            case "nickName" -> !userDao.existsByNickNameIgnoreCase(s);
            case "phoneNumber" -> !userDao.existsByPhoneNumber(s);
            default -> true;
        };
    }
    private boolean isDuplicate(String value) {
        return userDao.findByEmail(value).isPresent();
    }
}
