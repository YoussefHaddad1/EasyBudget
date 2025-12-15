package com.example.easybudget.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateFormatter {
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private static final SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public static String formatToDisplay(long timeInMillis) {
        return displayFormat.format(new Date(timeInMillis));
    }

    public static String formatToInput(long timeInMillis) {
        return dateFormat.format(new Date(timeInMillis));
    }

    public static Long parseFromInput(String dateStr) {
        try {
            return dateFormat.parse(dateStr).getTime();
        } catch (Exception e) {
            return null;
        }
    }

    public static String getCurrentDateString() {
        return dateFormat.format(new Date());
    }

    public static boolean isToday(long timeInMillis) {
        Calendar calendar = Calendar.getInstance();
        Calendar todayCalendar = Calendar.getInstance();
        todayCalendar.setTime(new Date(timeInMillis));
        return calendar.get(Calendar.YEAR) == todayCalendar.get(Calendar.YEAR) &&
                calendar.get(Calendar.DAY_OF_YEAR) == todayCalendar.get(Calendar.DAY_OF_YEAR);
    }

    public static boolean isThisWeek(long timeInMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        long weekStart = calendar.getTimeInMillis();
        calendar.add(Calendar.DAY_OF_YEAR, 7);
        long weekEnd = calendar.getTimeInMillis();
        return timeInMillis >= weekStart && timeInMillis < weekEnd;
    }
}

