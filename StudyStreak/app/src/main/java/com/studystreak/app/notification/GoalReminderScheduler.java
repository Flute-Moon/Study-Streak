package com.studystreak.app.notification;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

/**
 * Schedules two daily reminders via WorkManager — one in the morning and
 * one in the evening — feeding the slot value into the worker so it can
 * pick the right copy + behaviour. Both are idempotent so calling
 * {@link #scheduleAll(Context)} on every app start is safe.
 */
public final class GoalReminderScheduler {

    private static final String UNIQUE_MORNING = "studystreak.goal-morning";
    private static final String UNIQUE_EVENING = "studystreak.goal-evening";

    private static final int MORNING_HOUR = 9;   // 9 AM
    private static final int EVENING_HOUR = 20;  // 8 PM

    private GoalReminderScheduler() {}

    public static void scheduleAll(Context ctx) {
        scheduleSlot(ctx, UNIQUE_MORNING, GoalReminderWorker.SLOT_MORNING, MORNING_HOUR);
        scheduleSlot(ctx, UNIQUE_EVENING, GoalReminderWorker.SLOT_EVENING, EVENING_HOUR);
    }

    public static void cancelAll(Context ctx) {
        WorkManager wm = WorkManager.getInstance(ctx);
        wm.cancelUniqueWork(UNIQUE_MORNING);
        wm.cancelUniqueWork(UNIQUE_EVENING);
    }

    private static void scheduleSlot(Context ctx, String uniqueName, String slot, int targetHour) {
        Data input = new Data.Builder()
            .putString(GoalReminderWorker.DATA_SLOT, slot)
            .build();

        Constraints constraints = new Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build();

        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                GoalReminderWorker.class,
                24, TimeUnit.HOURS)
            .setInputData(input)
            .setConstraints(constraints)
            .setInitialDelay(initialDelayMillis(targetHour), TimeUnit.MILLISECONDS)
            .build();

        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
            uniqueName,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        );
    }

    private static long initialDelayMillis(int targetHour) {
        Calendar now    = Calendar.getInstance();
        Calendar target = (Calendar) now.clone();
        target.set(Calendar.HOUR_OF_DAY, targetHour);
        target.set(Calendar.MINUTE,      0);
        target.set(Calendar.SECOND,      0);
        target.set(Calendar.MILLISECOND, 0);
        if (target.before(now)) target.add(Calendar.DAY_OF_YEAR, 1);
        return target.getTimeInMillis() - now.getTimeInMillis();
    }
}
