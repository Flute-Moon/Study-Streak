package com.studystreak.app;

import android.app.Application;

import com.studystreak.app.data.db.AppDatabase;
import com.studystreak.app.data.repository.ProblemRepository;
import com.studystreak.app.data.settings.SettingsRepository;
import com.studystreak.app.notification.GoalReminderScheduler;

/**
 * Process-level singleton. Holds the long-lived dependencies — repositories
 * and settings — and wires them together at startup so individual
 * ViewModels never have to.
 *
 * <p>StudyStreak is fully offline: all data lives in Room; no accounts, no
 * network, no API keys are ever required.
 */
public class StudyStreakApp extends Application {

    private ProblemRepository  repository;
    private SettingsRepository settings;

    @Override
    public void onCreate() {
        super.onCreate();

        AppDatabase db = AppDatabase.get(this);
        settings   = new SettingsRepository(this);
        repository = new ProblemRepository(db);

        // Schedule the daily reminders (idempotent).
        GoalReminderScheduler.scheduleAll(this);
    }

    public ProblemRepository  getRepository() { return repository; }
    public SettingsRepository getSettings()   { return settings; }
}
