package com.habittracker.app.utilities;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {
    private static final ThreadLocal<SimpleDateFormat> ISO_FORMAT =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd", Locale.US));
    private static final ThreadLocal<SimpleDateFormat> DISPLAY_FORMAT =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("MMM dd, yyyy", Locale.US));
    private static final ThreadLocal<SimpleDateFormat> MONTH_YEAR_FORMAT =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("MMMM yyyy", Locale.US));

    private DateUtils() {
    }

    public static String getTodayIso() {
        SimpleDateFormat fmt = ISO_FORMAT.get();
        return fmt != null ? fmt.format(new Date()) : "";
    }

    public static String formatIso(Calendar calendar) {
        SimpleDateFormat fmt = ISO_FORMAT.get();
        return fmt != null ? fmt.format(calendar.getTime()) : "";
    }

    public static String formatDisplay(String isoDate) {
        SimpleDateFormat isoFmt = ISO_FORMAT.get();
        SimpleDateFormat dispFmt = DISPLAY_FORMAT.get();
        if (isoFmt == null || dispFmt == null || isoDate == null) return isoDate;
        try {
            Date date = isoFmt.parse(isoDate);
            return date != null ? dispFmt.format(date) : isoDate;
        } catch (ParseException e) {
            return isoDate;
        }
    }

    public static String formatMonthYear(Calendar calendar) {
        SimpleDateFormat fmt = MONTH_YEAR_FORMAT.get();
        return fmt != null ? fmt.format(calendar.getTime()) : "";
    }

    public static String getDaysAgoIso(int daysAgo) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo);
        SimpleDateFormat fmt = ISO_FORMAT.get();
        return fmt != null ? fmt.format(cal.getTime()) : "";
    }

    public static Calendar parseIso(String isoDate) {
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat fmt = ISO_FORMAT.get();
        if (fmt == null || isoDate == null) return cal;
        try {
            Date d = fmt.parse(isoDate);
            if (d != null) cal.setTime(d);
        } catch (ParseException ignored) {
        }
        return cal;
    }
}
