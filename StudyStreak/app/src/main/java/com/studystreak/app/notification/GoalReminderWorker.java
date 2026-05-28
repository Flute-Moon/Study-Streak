package com.studystreak.app.notification;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.studystreak.app.StudyStreakApp;
import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.data.repository.ProblemRepository;
import com.studystreak.app.data.settings.SettingsRepository;

import java.util.Calendar;
import java.util.List;

/**
 * Goal-aware reminder. Runs twice per day (morning + evening) and posts a
 * smart notification depending on the user's daily goal and progress:
 *
 * <ul>
 *   <li><b>Morning slot</b>: if a daily goal is set, suggest the target.
 *       Otherwise fall back to "you have N reviews due today".</li>
 *   <li><b>Evening slot</b>: only fires if the user is BEHIND on the goal.
 *       Hits a softer "still time today" message.</li>
 * </ul>
 *
 * <p>Slot is passed via input data ({@link #DATA_SLOT}).
 */
public class GoalReminderWorker extends Worker {

    public static final String DATA_SLOT     = "slot";
    public static final String SLOT_MORNING  = "morning";
    public static final String SLOT_EVENING  = "evening";

    public GoalReminderWorker(@NonNull Context ctx, @NonNull WorkerParameters params) {
        super(ctx, params);
    }

    @NonNull @Override
    public Result doWork() {
        Context ctx = getApplicationContext();
        StudyStreakApp app = (StudyStreakApp) ctx.getApplicationContext();
        ProblemRepository repo = app.getRepository();
        SettingsRepository settings = app.getSettings();

        String slot = getInputData().getString(DATA_SLOT);
        if (slot == null) slot = SLOT_MORNING;

        // Honor user toggles
        if (SLOT_MORNING.equals(slot) && !settings.isMorningReminderEnabled()) return Result.success();
        if (SLOT_EVENING.equals(slot) && !settings.isEveningReminderEnabled()) return Result.success();

        long now = System.currentTimeMillis();
        int goal = settings.getDailyGoal();
        int solvedToday = countSolvedToday(repo, now);
        int dueNow = countDue(repo, now);

        if (SLOT_MORNING.equals(slot)) {
            if (goal > 0) {
                NotificationHelper.showGoalMorning(ctx, goal, dueNow);
            } else if (dueNow > 0) {
                // No goal set — keep the legacy review-only reminder behaviour.
                NotificationHelper.showReviewReminder(ctx, dueNow);
            }
        } else { // EVENING
            if (goal <= 0) return Result.success();
            if (solvedToday >= goal) {
                NotificationHelper.showGoalDone(ctx, goal);
            } else {
                NotificationHelper.showGoalEveningBehind(ctx, solvedToday, goal);
            }
        }

        return Result.success();
    }

    private int countSolvedToday(ProblemRepository repo, long now) {
        long startOfDay = startOfDayMillis(now);
        try {
            return repo.countAttemptsSinceSync(startOfDay);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private int countDue(ProblemRepository repo, long now) {
        try {
            List<Problem> due = repo.getDueSync(now);
            return due == null ? 0 : due.size();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static long startOfDayMillis(long now) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(now);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE,      0);
        c.set(Calendar.SECOND,      0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
