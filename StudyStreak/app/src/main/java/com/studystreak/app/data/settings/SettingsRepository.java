package com.studystreak.app.data.settings;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/**
 * Persists user settings — daily goal and reminder toggles — in a single
 * {@link SharedPreferences} file. Each getter exposes a {@link LiveData}
 * so the UI reacts immediately when settings change.
 *
 * <p>This repository is process-wide and held by {@link com.studystreak.app.StudyStreakApp}.
 */
public class SettingsRepository {

    private static final String PREFS = "studystreak.settings";

    /** 0 means "daily goal off". Any positive int is the target count. */
    private static final String KEY_DAILY_GOAL              = "daily_goal";
    private static final int    DEFAULT_DAILY_GOAL          = 0;

    private static final String KEY_MORNING_REMINDER        = "reminder_morning_enabled";
    private static final String KEY_EVENING_REMINDER        = "reminder_evening_enabled";

    private final SharedPreferences prefs;

    private final MutableLiveData<Integer> dailyGoal       = new MutableLiveData<>();
    private final MutableLiveData<Boolean> morningEnabled  = new MutableLiveData<>();
    private final MutableLiveData<Boolean> eveningEnabled  = new MutableLiveData<>();

    public SettingsRepository(Context ctx) {
        this.prefs = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        // seed initial values
        dailyGoal.setValue(getDailyGoal());
        morningEnabled.setValue(isMorningReminderEnabled());
        eveningEnabled.setValue(isEveningReminderEnabled());
    }

    // ============== DAILY GOAL ==============

    public int getDailyGoal() {
        return prefs.getInt(KEY_DAILY_GOAL, DEFAULT_DAILY_GOAL);
    }

    public void setDailyGoal(int n) {
        prefs.edit().putInt(KEY_DAILY_GOAL, Math.max(0, n)).apply();
        dailyGoal.postValue(getDailyGoal());
    }

    public LiveData<Integer> observeDailyGoal() { return dailyGoal; }

    public boolean isDailyGoalEnabled() { return getDailyGoal() > 0; }

    // ============== REMINDERS ==============

    public boolean isMorningReminderEnabled() {
        return prefs.getBoolean(KEY_MORNING_REMINDER, true);
    }
    public void setMorningReminderEnabled(boolean v) {
        prefs.edit().putBoolean(KEY_MORNING_REMINDER, v).apply();
        morningEnabled.postValue(v);
    }
    public LiveData<Boolean> observeMorningReminder() { return morningEnabled; }

    public boolean isEveningReminderEnabled() {
        return prefs.getBoolean(KEY_EVENING_REMINDER, true);
    }
    public void setEveningReminderEnabled(boolean v) {
        prefs.edit().putBoolean(KEY_EVENING_REMINDER, v).apply();
        eveningEnabled.postValue(v);
    }
    public LiveData<Boolean> observeEveningReminder() { return eveningEnabled; }
}
