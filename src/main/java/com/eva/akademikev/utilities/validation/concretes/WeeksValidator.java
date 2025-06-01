package com.eva.akademikev.utilities.validation.concretes;

import com.eva.akademikev.utilities.validation.abstracts.ValidWeeks;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.*;
import java.util.Calendar;
public class WeeksValidator implements ConstraintValidator<ValidWeeks, List<Date>> {

    @Override
    public void initialize(ValidWeeks constraintAnnotation) {
    }

    @Override
    public boolean isValid(List<Date> dates, ConstraintValidatorContext context) {
        if (dates == null || dates.size() != 4) {
            return false;
        }

        // Hafta numaralarını tutmak için set oluştur
        Set<Integer> weeks = new HashSet<>();
        Calendar calendar = Calendar.getInstance();

        for (Date date : dates) {
            calendar.setTime(date);
            int weekOfMonth = calendar.get(Calendar.WEEK_OF_MONTH);

            // Eğer bu hafta zaten varsa, aynı haftada başka bir gün eklenmeye çalışılıyor demektir
            if (!weeks.add(weekOfMonth)) {
                // Özel hata mesajı oluştur
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                        weekOfMonth + ". haftada birden fazla ders tanımlanamaz"
                ).addConstraintViolation();
                return false;
            }
        }

        // Ardışık hafta kontrolü
        List<Integer> sortedWeeks = new ArrayList<>(weeks);
        Collections.sort(sortedWeeks);

        // Haftaların sırası kontrol edilebilir
        // Örneğin: 1,2,3,4 şeklinde olmalı
        for (int i = 1; i < sortedWeeks.size(); i++) {
            if (sortedWeeks.get(i) - sortedWeeks.get(i-1) != 1) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                        "Dersler ardışık haftalarda olmalıdır"
                ).addConstraintViolation();
                return false;
            }
        }

        return true;
    }
}
