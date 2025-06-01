package com.eva.akademikev.utilities.validation.concretes;

import com.eva.akademikev.utilities.validation.abstracts.ValidIban;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

public class IbanValidator implements ConstraintValidator<ValidIban, String> {
    @Override
    public boolean isValid(String iban, ConstraintValidatorContext constraintValidatorContext) {
        iban = iban.replaceAll("\\s", "").toUpperCase();

        if (iban.length() < 5) {
            return false;
        }
        if (!iban.substring(0, 2).matches("[A-Z]{2}")) {
            return false;
        }
        if (!iban.substring(2, 4).matches("\\d{2}")) {
            return false;
        }
        Map<String, Integer> countryLengths = new HashMap<>();
        countryLengths.put("TR", 26);
        String countryCode = iban.substring(0, 2);
        Integer expectedLength = countryLengths.get(countryCode);
        if (expectedLength != null && iban.length() != expectedLength) {
            return false;
        }
        return checkMod97(iban);
    }
    private static boolean checkMod97(String iban) {
        String rearranged = iban.substring(4) + iban.substring(0, 4);
        StringBuilder numericIban = new StringBuilder();
        for (char c : rearranged.toCharArray()) {
            if (Character.isLetter(c)) {
                numericIban.append(c - 'A' + 10);
            } else {
                numericIban.append(c);
            }
        }
        BigInteger numeric = new BigInteger(numericIban.toString());
        return numeric.mod(BigInteger.valueOf(97)).equals(BigInteger.ONE);
    }
}
