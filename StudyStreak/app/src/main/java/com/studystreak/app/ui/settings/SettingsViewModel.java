package com.studystreak.app.ui.settings;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.studystreak.app.data.settings.SettingsRepository;

/**
 * Drives the Settings screen — exposes the user's preferences and provides
 * setters for them. Offline-only: nothing here talks to a network.
 */
public class SettingsViewModel extends ViewModel {

    private final SettingsRepository settings;

    public SettingsViewModel(SettingsRepository settings) {
        this.settings = settings;
    }

    // ============== Settings exposure ==============

    public LiveData<Integer> getDailyGoal()      { return settings.observeDailyGoal(); }
    public LiveData<Boolean> getMorningEnabled() { return settings.observeMorningReminder(); }
    public LiveData<Boolean> getEveningEnabled() { return settings.observeEveningReminder(); }

    // ============== Mutations ==============

    public void setDailyGoal(int n)         { settings.setDailyGoal(n); }
    public void setMorning(boolean enabled) { settings.setMorningReminderEnabled(enabled); }
    public void setEvening(boolean enabled) { settings.setEveningReminderEnabled(enabled); }
}
