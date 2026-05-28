package com.studystreak.app.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.data.repository.ProblemRepository;
import com.studystreak.app.domain.StreakCalculator;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeViewModel extends ViewModel {

    private static final long ONE_DAY_MILLIS = 24L * 60 * 60 * 1000;
    private static final long STREAK_LOOKBACK_DAYS = 365;

    private final ProblemRepository repo;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MediatorLiveData<List<Problem>> problems = new MediatorLiveData<>();

    private final MutableLiveData<StreakCalculator.StreakResult> streak = new MutableLiveData<>(
        new StreakCalculator.StreakResult(0, 0)
    );

    /** Captures "now" as a LiveData so observeDueCount stays accurate when
     *  the user crosses midnight without leaving the screen. Refreshed on
     *  {@link #refreshStreak()}. */
    private final MutableLiveData<Long> nowMillis = new MutableLiveData<>(System.currentTimeMillis());

    private final LiveData<Integer> dueCount;
    private final LiveData<Integer> totalCount;

    public HomeViewModel(ProblemRepository repo) {
        this.repo = repo;

        // Switch the source whenever the search query changes.
        LiveData<List<Problem>> source = Transformations.switchMap(searchQuery, q ->
            (q == null || q.trim().isEmpty()) ? repo.observeAll() : repo.search(q.trim())
        );
        problems.addSource(source, problems::setValue);

        // Due count refreshes if `nowMillis` is bumped.
        dueCount = Transformations.switchMap(nowMillis, repo::observeDueCount);
        totalCount = repo.observeTotalCount();

        refreshStreak();
    }

    public LiveData<List<Problem>> getProblems()                    { return problems; }
    public LiveData<Integer> getDueCount()                          { return dueCount; }
    public LiveData<Integer> getTotalCount()                        { return totalCount; }
    public LiveData<StreakCalculator.StreakResult> getStreak()      { return streak; }

    public void setSearchQuery(String q) { searchQuery.setValue(q); }

    public void refreshStreak() {
        // Re-arm the now-based queries
        nowMillis.postValue(System.currentTimeMillis());

        io.execute(() -> {
            long since = System.currentTimeMillis() - STREAK_LOOKBACK_DAYS * ONE_DAY_MILLIS;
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
