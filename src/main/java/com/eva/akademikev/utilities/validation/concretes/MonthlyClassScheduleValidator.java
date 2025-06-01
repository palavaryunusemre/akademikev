package com.eva.akademikev.utilities.validation.concretes;

import com.eva.akademikev.utilities.validation.abstracts.ValidMonthlySchedule;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
public class MonthlyClassScheduleValidator implements ConstraintValidator<ValidMonthlySchedule, List<LocalDateTime>> {

    @Override
    public boolean isValid(List<LocalDateTime> dates, ConstraintValidatorContext context) {
        try {
            if (dates == null || dates.isEmpty()) {
                addError(context, "Ders tarihleri boş olamaz");
                return false;
            }

            LocalDateTime now = LocalDateTime.now();

            List<LocalDateTime> sortedDates = new ArrayList<>(dates);
            Collections.sort(sortedDates);

            Set<LocalDateTime> uniqueDates = new HashSet<>();
            for (LocalDateTime date : dates) {
                if (date == null) {
                    addError(context, "Tarih değeri null olamaz");
                    return false;
                }
                if (date.isBefore(now)) {
                    addError(context, "Geçmiş tarihli ders tanımlanamaz");
                    return false;
                }
                if (!uniqueDates.add(date)) {
                    addError(context, date + " tarihi birden fazla kez seçilmiş");
                    return false;
                }
            }
            for (int i = 0; i < sortedDates.size() - 1; i++) {
                LocalDateTime currentDate = sortedDates.get(i);
                LocalDateTime nextDate = sortedDates.get(i + 1);

                // Dersler arası minimum 1 saat ara olmalı
                if (nextDate.isBefore(currentDate.plusHours(1)) ||
                        nextDate.equals(currentDate.plusHours(1))) {
                    addError(context, "Dersler arasında en az 1 saat ara olmalıdır");
                    return false;
                }
            }
            return true;

        } catch (Exception e) {
            addError(context, "Doğrulama işlemi sırasında bir hata oluştu: " + e.getMessage());
            return false;
        }
    }

    private void addError(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode("dates")
                .addConstraintViolation();
    }
}