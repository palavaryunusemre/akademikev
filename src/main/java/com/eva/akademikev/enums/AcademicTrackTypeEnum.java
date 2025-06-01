package com.eva.akademikev.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum AcademicTrackTypeEnum {
    EA("EA"),SAY("SAY"),SOZ("SÖZ"),DIL("DİL");
    private final String value;

    public static boolean contains(String input) {
        for (AcademicTrackTypeEnum type : values()) {
            if (type.name().equalsIgnoreCase(input)) {
                return true;
            }
        }
        return false;
    }
}
