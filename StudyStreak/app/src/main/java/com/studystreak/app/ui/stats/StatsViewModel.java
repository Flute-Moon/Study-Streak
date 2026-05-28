package com.studystreak.app.ui.stats;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.studystreak.app.data.db.DayBucket;
import com.studystreak.app.data.db.TopicCount;
import com.studystreak.app.data.repository.ProblemRepository;
import com.studystreak.app.domain.StreakCalculator;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StatsViewModel extends ViewModel {

    private static final long ONE_DAY_MILLIS = 24L * 60 * 60 * 1000;
    private static final int  ACTIVITY_WINDOW_DAYS = 30;

    private final ProblemRepository repo;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private final MutableLiveData<StreakCalculator.StreakResult> streak = new MutableLiveData<>();

    public StatsViewModel(ProblemRepository repo) {
        this.repo = repo;
        recomputeStreak();
    }

    public LiveData<Integer>          getTotal()           { return repo.observeTotalCount(); }
    public LiveData<Integer>          getEasy()            { return repo.observeEasyCount(); }
    public LiveData<Integer>          getMedium()          { return repo.observeMediumCount(); }
    public LiveData<Integer>          getHard()            { return repo.observeHardCount(); }
    public LiveData<List<TopicCount>> getTopicBreakdown()  { return repo.observeTopicBreakdown(); }
    public LiveData<List<DayBucket>>  getDailyActivity() {
        long since = System.currentTimeMillis() - ACTIVITY_WINDOW_DAYS * ONE_DAY_MILLIS;
        return repo.observeDailyActivity(since);
    }

    public LiveData<StreakCalculator.StreakResult> getStreak() { return streak; }

    public void recomputeStreak() {
        io.execute(() -> {
            long since = System.currentTimeMillis() - 365L * ONE_DAY_MILLIS;
            List<Long> days = repo.getActiveDaysSinceSync(since);
            streak.postValue(StreakCalculator.compute(days, System.currentTimeMillis()));
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        io.shutdown();
    }
}
