package com.eva.akademikev.utilities.validation.models;

import java.util.Objects;

public class YearMonth {
    private final int year;
    private final int month;

    private YearMonth(int year, int month) {
        this.year = year;
        this.month = month;
    }

    public static YearMonth of(int year, int month) {
        return new YearMonth(year, month);
    }

    public int getMonth() {
        return month;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        YearMonth yearMonth = (YearMonth) o;
        return year == yearMonth.year && month == yearMonth.month;
    }

    @Override
    public int hashCode() {
        return Objects.hash(year, month);
    }
}