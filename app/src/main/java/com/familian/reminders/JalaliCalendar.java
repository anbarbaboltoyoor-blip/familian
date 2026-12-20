package com.familian.reminders;

import java.util.Calendar;

/** Small, dependency-free Solar Hijri/Gregorian converter for Persian date UI. */
final class JalaliCalendar {
    private static final int[] GREGORIAN_MONTH_DAYS = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
    private JalaliCalendar() { }

    static int[] fromEpochMillis(long millis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(millis);
        return fromGregorian(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
    }

    static int[] fromGregorian(int year, int month, int day) {
        int gy = year - 1600;
        int gm = month - 1;
        int gd = day - 1;
        long dayNumber = 365L * gy + (gy + 3) / 4 - (gy + 99) / 100 + (gy + 399) / 400;
        for (int i = 0; i < gm; i++) dayNumber += gregorianMonthLength(year, i + 1);
        dayNumber += gd;

        long persianDayNumber = dayNumber - 79;
        long cycles = persianDayNumber / 12053;
        persianDayNumber %= 12053;
        int jy = 979 + (int) (33 * cycles) + 4 * (int) (persianDayNumber / 1461);
        persianDayNumber %= 1461;
        if (persianDayNumber >= 366) {
            jy += (int) ((persianDayNumber - 1) / 365);
            persianDayNumber = (persianDayNumber - 1) % 365;
        }
        int jm;
        int jd;
        if (persianDayNumber < 186) {
            jm = 1 + (int) (persianDayNumber / 31);
            jd = 1 + (int) (persianDayNumber % 31);
        } else {
            persianDayNumber -= 186;
            jm = 7 + (int) (persianDayNumber / 30);
            jd = 1 + (int) (persianDayNumber % 30);
        }
        return new int[]{jy, jm, jd};
    }

    static long toEpochMillis(int jalaliYear, int jalaliMonth, int jalaliDay, int hour, int minute) {
        if (jalaliMonth < 1 || jalaliMonth > 12 || jalaliDay < 1 || jalaliDay > daysInMonth(jalaliYear, jalaliMonth)) {
            throw new IllegalArgumentException("Invalid Solar Hijri date");
        }
        int[] gregorian = toGregorianParts(jalaliYear, jalaliMonth, jalaliDay);
        Calendar result = Calendar.getInstance();
        result.clear();
        result.setLenient(false);
        result.set(gregorian[0], gregorian[1] - 1, gregorian[2], hour, minute, 0);
        return result.getTimeInMillis();
    }

    private static int[] toGregorianParts(int jalaliYear, int jalaliMonth, int jalaliDay) {
        long jy = jalaliYear - 979L;
        long dayNumber = 365 * jy + (jy / 33) * 8 + ((jy % 33) + 3) / 4;
        dayNumber += jalaliMonth <= 6 ? (jalaliMonth - 1) * 31L : 186L + (jalaliMonth - 7) * 30L;
        dayNumber += jalaliDay - 1L;
        long gregorianDayNumber = dayNumber + 79;

        int gy = 1600 + 400 * (int) (gregorianDayNumber / 146097);
        gregorianDayNumber %= 146097;
        boolean leap = true;
        if (gregorianDayNumber >= 36525) {
            gregorianDayNumber--;
            gy += 100 * (int) (gregorianDayNumber / 36524);
            gregorianDayNumber %= 36524;
            if (gregorianDayNumber >= 365) gregorianDayNumber++;
            else leap = false;
        }
        gy += 4 * (int) (gregorianDayNumber / 1461);
        gregorianDayNumber %= 1461;
        if (gregorianDayNumber >= 366) {
            leap = false;
            gregorianDayNumber--;
            gy += (int) (gregorianDayNumber / 365);
            gregorianDayNumber %= 365;
        }
        int gm = 1;
        while (gm <= 12) {
            int monthLength = gregorianMonthLength(gy, gm);
            if (gregorianDayNumber < monthLength) break;
            gregorianDayNumber -= monthLength;
            gm++;
        }
        if (gm > 12) throw new IllegalArgumentException("Unable to convert Solar Hijri date");
        return new int[]{gy, gm, (int) gregorianDayNumber + 1};
    }

    static int daysInMonth(int year, int month) {
        if (month >= 1 && month <= 6) return 31;
        if (month >= 7 && month <= 11) return 30;
        if (month == 12) return isLeapYear(year) ? 30 : 29;
        throw new IllegalArgumentException("Invalid Solar Hijri month");
    }

    static boolean isLeapYear(int year) {
        int[] start = toGregorianParts(year, 1, 1);
        int[] next = toGregorianParts(year + 1, 1, 1);
        return gregorianSerial(next[0], next[1], next[2]) - gregorianSerial(start[0], start[1], start[2]) == 366;
    }

    private static long gregorianSerial(int year, int month, int day) {
        int adjustedYear = year - 1600;
        long serial = 365L * adjustedYear + (adjustedYear + 3) / 4 - (adjustedYear + 99) / 100 + (adjustedYear + 399) / 400;
        for (int currentMonth = 1; currentMonth < month; currentMonth++) serial += gregorianMonthLength(year, currentMonth);
        return serial + day - 1;
    }

    private static int gregorianMonthLength(int year, int month) {
        if (month == 2 && isGregorianLeapYear(year)) return 29;
        return GREGORIAN_MONTH_DAYS[month - 1];
    }

    private static boolean isGregorianLeapYear(int year) {
        return year % 4 == 0 && (year % 100 != 0 || year % 400 == 0);
    }
}
