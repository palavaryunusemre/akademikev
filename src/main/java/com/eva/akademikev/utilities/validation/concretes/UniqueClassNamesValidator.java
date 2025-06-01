package com.eva.akademikev.utilities.validation.concretes;

import com.eva.akademikev.types.dtos.input.ClassInput;
import com.eva.akademikev.utilities.validation.abstracts.UniqueClassNames;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class UniqueClassNamesValidator implements ConstraintValidator<UniqueClassNames, List<ClassInput>> {

    @Override
    public void initialize(UniqueClassNames constraintAnnotation) {
    }

    @Override
    public boolean isValid(List<ClassInput> classInputs, ConstraintValidatorContext context) {
        if (classInputs == null || classInputs.isEmpty()) {
            return true;
        }

        Set<String> uniqueNames = new HashSet<>();
        Set<String> duplicateNames = classInputs.stream()
                .map(ClassInput::getClassName)
                .filter(name -> !uniqueNames.add(name))
                .collect(Collectors.toSet());

        if (!duplicateNames.isEmpty()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            String.format("Şu sınıf isimleri tekrar edilmiştir: %s",
                                    String.join(", ", duplicateNames)))
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}
