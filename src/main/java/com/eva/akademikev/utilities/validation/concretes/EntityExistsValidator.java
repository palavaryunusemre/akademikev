package com.eva.akademikev.utilities.validation.concretes;

import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
@RequiredArgsConstructor
public class EntityExistsValidator implements ConstraintValidator<EntityExists, Object> {
    private final EntityManager entityManager;
    private Class<?> entityClass;
    @Override
    public void initialize(EntityExists constraintAnnotation) {
        entityClass = constraintAnnotation.entity();
    }
    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        if (value instanceof Collection<?>) {
            return ((Collection<?>) value).stream()
                    .allMatch(item -> entityManager.find(entityClass, item) != null);
        }
        return entityManager.find(entityClass, value) != null;
    }
}

