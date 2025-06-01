package com.eva.akademikev.utilities.validation.concretes;

import com.eva.akademikev.utilities.validation.abstracts.CollectionEntityExists;
import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
@RequiredArgsConstructor
public class CollectionEntityExistsValidator implements ConstraintValidator<CollectionEntityExists, Collection<?>> {
    private final EntityManager entityManager;
    private Class<?> entityClass;

    @Override
    public void initialize(CollectionEntityExists constraintAnnotation) {
        entityClass = constraintAnnotation.entity();
    }

    @Override
    public boolean isValid(Collection<?> values, ConstraintValidatorContext context) {
        if (values == null || values.isEmpty()) {
            return false;
        }

        return values.stream()
                .allMatch(value -> entityManager.find(entityClass, value) != null);
    }
}
