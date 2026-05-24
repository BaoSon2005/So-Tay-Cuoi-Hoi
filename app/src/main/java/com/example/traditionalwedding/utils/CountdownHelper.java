package com.example.traditionalwedding.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CountdownHelper {

    private static final long MINUTE_MILLIS = 60_000L;
    private static final long HOUR_MILLIS = 60L * MINUTE_MILLIS;
    private static final long DAY_MILLIS = 24L * HOUR_MILLIS;

    private CountdownHelper() {
    }

    public static long calculateDays(String weddingDate) {
        TimeParts parts = calculateTimeParts(weddingDate, System.currentTimeMillis());
        return parts.days;
    }

    public static TimeParts calculateTimeParts(String weddingDateIso, long nowMillis) {
        long targetMillis = getWeddingTimeMillis(weddingDateIso);
        long diff = Math.max(0L, targetMillis - nowMillis);
        long days = diff / DAY_MILLIS;
        long hours = (diff % DAY_MILLIS) / HOUR_MILLIS;
        long minutes = (diff % HOUR_MILLIS) / MINUTE_MILLIS;
        return new TimeParts(days, hours, minutes, diff <= 0L && targetMillis > 0L);
    }

    public static long getWeddingTimeMillis(String weddingDateIso) {
        if (weddingDateIso == null || weddingDateIso.trim().isEmpty()) {
            return 0L;
        }
        try {
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            formatter.setLenient(false);
            Date parsedDate = formatter.parse(weddingDateIso);
            if (parsedDate == null) {
                return 0L;
            }

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(parsedDate);
            calendar.set(Calendar.HOUR_OF_DAY, 8);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            return calendar.getTimeInMillis();
        } catch (Exception exception) {
            return 0L;
        }
    }

    public static String toVietnameseDateLabel(String weddingDateIso) {
        long millis = getWeddingTimeMillis(weddingDateIso);
        if (millis <= 0L) {
            return Constants.WEDDING_DATE_LABEL;
        }
        return new SimpleDateFormat("'Ngày cưới:' dd/MM/yyyy", Locale.getDefault()).format(new Date(millis));
    }

    public static class TimeParts {
        public final long days;
        public final long hours;
        public final long minutes;
        public final boolean finished;

        public TimeParts(long days, long hours, long minutes, boolean finished) {
            this.days = days;
            this.hours = hours;
            this.minutes = minutes;
            this.finished = finished;
        }
    }
}
