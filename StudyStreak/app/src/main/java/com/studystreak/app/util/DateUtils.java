package com.studystreak.app.util;

import android.content.Context;

import com.studystreak.app.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {

    private static final long ONE_MIN  = 60_000L;
    private static final long ONE_HOUR = 60 * ONE_MIN;
    private static final long ONE_DAY  = 24 * ONE_HOUR;

    private DateUtils() {}

    /** "Due in 3 days" / "Overdue 2 days" / "Due today" */
    public static String formatDueRelative(Context ctx, long targetMillis, long nowMillis) {
        long diff = targetMillis - nowMillis;
        long days = Math.round((double) diff / ONE_DAY);

        if (days == 0)        return ctx.getString(R.string.due_today);
        if (days == 1)        return ctx.getString(R.string.due_tomorrow);
        if (days == -1)       return ctx.getString(R.string.overdue_yesterday);
        if (days >  1)        return ctx.getString(R.string.due_in_days, (int) days);
        return ctx.getString(R.string.overdue_by_days, (int) Math.abs(days));
    }

    public static String formatDate(long millis) {
        if (millis <= 0) return "—";
        return new SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(new Date(millis));
    }

    public static String formatShortDate(long millis) {
        if (millis <= 0) return "—";
        return new SimpleDateFormat("d MMM", Locale.getDefault()).format(new Date(millis));
    }

    public static long startOfDay(long millis) {
        return (millis / ONE_DAY) * ONE_DAY;
    }
}
