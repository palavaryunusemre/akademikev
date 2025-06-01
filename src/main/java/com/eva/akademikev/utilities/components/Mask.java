package com.eva.akademikev.utilities.components;

import org.springframework.stereotype.Component;

@Component
public class Mask {
    public String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) return phone;
        return "******" + phone.substring(phone.length() - 4);
    }

    public String maskIdentity(String identity) {
        if (identity == null || identity.length() < 4) return identity;
        return "******" + identity.substring(identity.length() - 4);
    }

    public String maskStudentName(String firstName, String lastName) {
        if (firstName == null || firstName.isEmpty() || lastName == null || lastName.isEmpty()) {
            return "****";
        }

        return firstName.substring(0, 1) + "*** " + lastName.substring(0, 1) + "***";
    }
}
