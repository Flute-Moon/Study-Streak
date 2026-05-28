package com.studystreak.app.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.studystreak.app.R;
import com.studystreak.app.ui.MainActivity;

public final class NotificationHelper {

    public static final String CHANNEL_ID                     = "studystreak.reviews";
    public static final int    REMINDER_NOTIFICATION_ID       = 1001;
    public static final int    GOAL_MORNING_NOTIFICATION_ID   = 1002;
    public static final int    GOAL_EVENING_NOTIFICATION_ID   = 1003;
    public static final int    GOAL_DONE_NOTIFICATION_ID      = 1004;

    private NotificationHelper() {}

    public static void ensureChannel(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager mgr = ctx.getSystemService(NotificationManager.class);
            if (mgr == null) return;
            NotificationChannel ch = mgr.getNotificationChannel(CHANNEL_ID);
            if (ch == null) {
                ch = new NotificationChannel(
                    CHANNEL_ID,
                    ctx.getString(R.string.channel_reviews),
                    NotificationManager.IMPORTANCE_DEFAULT);
                ch.setDescription(ctx.getString(R.string.channel_reviews_desc));
                mgr.createNotificationChannel(ch);
            }
        }
    }

    public static void showReviewReminder(Context ctx, int dueCount) {
        String body = dueCount <= 0
            ? ctx.getString(R.string.reminder_message_zero)
            : ctx.getString(R.string.reminder_message, dueCount);
        post(ctx, REMINDER_NOTIFICATION_ID,
            ctx.getString(R.string.reminder_title), body);
    }

    public static void showGoalMorning(Context ctx, int goal, int dueCount) {
        String body = (goal == 1)
            ? ctx.getString(R.string.goal_msg_morning, goal)
            : ctx.getString(R.string.goal_msg_morning_plural, goal);

        if (dueCount > 0) {
            body = body + "\n" + ctx.getString(R.string.reminder_message, dueCount);
        }
        post(ctx, GOAL_MORNING_NOTIFICATION_ID,
            ctx.getString(R.string.goal_title_morning), body);
    }

    public static void showGoalEveningBehind(Context ctx, int solvedToday, int goal) {
        String body = ctx.getString(R.string.goal_msg_evening_behind, solvedToday, goal);
        post(ctx, GOAL_EVENING_NOTIFICATION_ID,
            ctx.getString(R.string.goal_title_evening_behind), body);
    }

    public static void showGoalDone(Context ctx, int goal) {
        String body = ctx.getString(R.string.goal_msg_done, goal);
        post(ctx, GOAL_DONE_NOTIFICATION_ID,
            ctx.getString(R.string.goal_title_done), body);
    }

    /** Internal: build + post a notification with the standard chrome. */
    private static void post(Context ctx, int notificationId, String title, String body) {
        ensureChannel(ctx);

        Intent open = new Intent(ctx, MainActivity.class)
            .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) piFlags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, open, piFlags);

        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF6366F1)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pi);

        NotificationManager mgr = (NotificationManager)
            ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (mgr != null) mgr.notify(notificationId, b.build());
    }
}
