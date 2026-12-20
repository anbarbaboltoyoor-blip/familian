package com.familian.reminders;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

/** Offline Iranian public-holiday dates bundled for Solar Hijri years 1405 and 1406. */
final class IranHolidayCalendar {
    private static final Set<String> HOLIDAYS = new HashSet<>();
    static {
        // 1405 (2026-03-21 through 2027-03-20)
        add("2026-03-21", "2026-03-22", "2026-03-23", "2026-03-24", "2026-04-01", "2026-04-02",
                "2026-04-14", "2026-05-27", "2026-06-04", "2026-06-05", "2026-06-24", "2026-06-25",
                "2026-08-04", "2026-08-12", "2026-08-13", "2026-08-21", "2026-08-30", "2026-11-13",
                "2026-12-23", "2027-01-06", "2027-01-25", "2027-02-11", "2027-02-28", "2027-03-10",
                "2027-03-11", "2027-03-20");

        // 1406 (2027-03-21 through 2028-03-19)
        add("2027-03-21", "2027-03-22", "2027-03-23", "2027-03-24", "2027-04-01", "2027-04-02",
                "2027-04-03", "2027-05-17", "2027-05-25", "2027-06-04", "2027-06-05", "2027-06-14",
                "2027-06-15", "2027-07-25", "2027-08-02", "2027-08-03", "2027-08-11", "2027-08-20",
                "2027-11-02", "2027-12-12", "2027-12-26", "2028-01-13", "2028-02-11", "2028-02-17",
                "2028-02-27", "2028-02-28", "2028-03-19");
    }

    private IranHolidayCalendar() { }

    static long postponeToNextWorkingDay(long timeMillis) {
        Calendar date = Calendar.getInstance();
        date.setTimeInMillis(timeMillis);
        int safety = 0;
        while (isClosed(date) && safety++ < 14) date.add(Calendar.DAY_OF_YEAR, 1);
        return date.getTimeInMillis();
    }

    static boolean wasPostponed(long originalTime, long actualTime) {
        return actualTime > originalTime;
    }

    private static boolean isClosed(Calendar date) {
        if (date.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) return true;
        return HOLIDAYS.contains(String.format(java.util.Locale.US, "%04d-%02d-%02d",
                date.get(Calendar.YEAR), date.get(Calendar.MONTH) + 1, date.get(Calendar.DAY_OF_MONTH)));
    }

    private static void add(String... isoDates) {
        for (String date : isoDates) HOLIDAYS.add(date);
    }
}
