package com.studystreak.app.ui;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.studystreak.app.StudyStreakApp;
import com.studystreak.app.data.repository.ProblemRepository;
import com.studystreak.app.data.settings.SettingsRepository;
import com.studystreak.app.ui.add.AddProblemViewModel;
import com.studystreak.app.ui.detail.ProblemDetailViewModel;
import com.studystreak.app.ui.home.HomeViewModel;
import com.studystreak.app.ui.reviews.ReviewsViewModel;
import com.studystreak.app.ui.settings.SettingsViewModel;
import com.studystreak.app.ui.stats.StatsViewModel;

/**
 * Single factory wiring every ViewModel to the long-lived dependencies
 * held by {@link StudyStreakApp}.
 */
public class ViewModelFactory implements ViewModelProvider.Factory {

    private final ProblemRepository  repository;
    private final SettingsRepository settings;

    public ViewModelFactory(StudyStreakApp app) {
        this.repository = app.getRepository();
        this.settings   = app.getSettings();
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(HomeViewModel.class))
            return (T) new HomeViewModel(repository);
        if (modelClass.isAssignableFrom(ReviewsViewModel.class))
            return (T) new ReviewsViewModel(repository);
        if (modelClass.isAssignableFrom(AddProblemViewModel.class))
            return (T) new AddProblemViewModel(repository);
        if (modelClass.isAssignableFrom(StatsViewModel.class))
            return (T) new StatsViewModel(repository);
        if (modelClass.isAssignableFrom(ProblemDetailViewModel.class))
            return (T) new ProblemDetailViewModel(repository);
        if (modelClass.isAssignableFrom(SettingsViewModel.class))
            return (T) new SettingsViewModel(settings);

        throw new IllegalArgumentException("Unknown ViewModel: " + modelClass.getName());
    }
}
