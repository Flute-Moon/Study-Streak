package com.studystreak.app.data.repository;

import androidx.lifecycle.LiveData;

import com.studystreak.app.data.db.AppDatabase;
import com.studystreak.app.data.db.AttemptDao;
import com.studystreak.app.data.db.DayBucket;
import com.studystreak.app.data.db.ProblemDao;
import com.studystreak.app.data.db.TopicCount;
import com.studystreak.app.data.entity.Attempt;
import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.data.entity.ReviewResult;
import com.studystreak.app.domain.SpacedRepetitionEngine;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Single source of truth between the DAOs and the rest of the app.
 *
 * <p>Every write is dispatched on a background executor (Room forbids
 * main-thread I/O). All data lives locally — there is no cloud sync.
 */
public class ProblemRepository {

    private final ProblemDao problemDao;
    private final AttemptDao attemptDao;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public ProblemRepository(AppDatabase db) {
        this.problemDao = db.problemDao();
        this.attemptDao = db.attemptDao();
    }

    // ============== DAO accessors ==============

    public ProblemDao problemDao() { return problemDao; }
    public AttemptDao attemptDao() { return attemptDao; }

    // ============== Reads (LiveData) ==============

    public LiveData<List<Problem>>     observeAll()                { return problemDao.observeAll(); }
    public LiveData<Problem>           observeById(long id)        { return problemDao.observeById(id); }
    public LiveData<List<Problem>>     observeDueForReview(long n) { return problemDao.observeDueForReview(n); }
    public LiveData<Integer>           observeDueCount(long n)     { return problemDao.observeDueCount(n); }
    public LiveData<Integer>           observeTotalCount()         { return problemDao.observeTotalCount(); }
    public LiveData<Integer>           observeEasyCount()          { return problemDao.observeEasyCount(); }
    public LiveData<Integer>           observeMediumCount()        { return problemDao.observeMediumCount(); }
    public LiveData<Integer>           observeHardCount()          { return problemDao.observeHardCount(); }
    public LiveData<List<TopicCount>>  observeTopicBreakdown()     { return problemDao.observeTopicBreakdown(); }
    public LiveData<List<Problem>>     search(String q)            { return problemDao.search(q); }
    public LiveData<List<DayBucket>>   observeDailyActivity(long sinceMillis) {
        return attemptDao.observeDailyActivity(sinceMillis);
    }
    public LiveData<List<Attempt>>     observeAttemptsFor(long pid){ return attemptDao.observeForProblem(pid); }

    // ============== Synchronous reads (worker thread only) ==============

    public List<Long> getActiveDaysSinceSync(long sinceMillis) {
        return attemptDao.getActiveDaysSince(sinceMillis);
    }

    public List<Problem> getDueSync(long now)        { return problemDao.getDueSync(now); }
    public List<Problem> getAllProblemsSync()        { return problemDao.getAllSync(); }
    public List<Attempt> getAllAttemptsSync()        { return attemptDao.getAllSync(); }

    public int countAttemptsSinceSync(long since)    { return attemptDao.countAttemptsSinceSync(since); }

    // ============== Writes (dispatched to IO) ==============

    public void addNewProblem(Problem p) {
        io.execute(() -> {
            long now = System.currentTimeMillis();
            SpacedRepetitionEngine.Schedule s = SpacedRepetitionEngine.initial(now);
            p.firstSolvedAt    = now;
            p.lastReviewedAt   = now;
            p.nextReviewAt     = s.nextReviewAt;
            p.easeFactor       = s.easeFactor;
            p.intervalDays     = s.intervalDays;
            p.consecutiveCorrect = 0;
            p.totalAttempts    = 1;

            long pid = problemDao.insert(p);
            p.id = pid;

            Attempt a = new Attempt(pid, now, ReviewResult.SOLVED_WITH_EFFORT, 0);
            long aid = attemptDao.insert(a);
            a.id = aid;
        });
    }

    public void updateProblem(Problem p) {
        io.execute(() -> problemDao.update(p));
    }

    public void deleteProblem(Problem p) {
        io.execute(() -> problemDao.delete(p));
    }

    public void recordReview(long problemId, ReviewResult result, int timeTakenSeconds) {
        io.execute(() -> {
            Problem p = problemDao.getByIdSync(problemId);
            if (p == null) return;

            long now = System.currentTimeMillis();
            SpacedRepetitionEngine.Schedule s = SpacedRepetitionEngine.next(p, result, now);

            p.lastReviewedAt     = now;
            p.nextReviewAt       = s.nextReviewAt;
            p.easeFactor         = s.easeFactor;
            p.intervalDays       = s.intervalDays;
            p.consecutiveCorrect = s.consecutiveCorrect;
            p.totalAttempts++;

            problemDao.update(p);

            Attempt a = new Attempt(problemId, now, result, timeTakenSeconds);
            long aid = attemptDao.insert(a);
            a.id = aid;
        });
    }
}
