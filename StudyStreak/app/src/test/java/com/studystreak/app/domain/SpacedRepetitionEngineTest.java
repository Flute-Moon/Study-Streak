package com.studystreak.app.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.data.entity.ReviewResult;

import org.junit.Test;

public class SpacedRepetitionEngineTest {

    private static final long NOW = 1_700_000_000_000L; // fixed reference
    private static final long ONE_DAY = 24L * 60 * 60 * 1000;

    private Problem newProblem(double ease, int interval, int streakOk) {
        Problem p = new Problem();
        p.easeFactor = ease;
        p.intervalDays = interval;
        p.consecutiveCorrect = streakOk;
        return p;
    }

    @Test
    public void freshProblem_initialIntervalIsOneDay() {
        SpacedRepetitionEngine.Schedule s = SpacedRepetitionEngine.initial(NOW);
        assertEquals(1, s.intervalDays);
        assertEquals(2.5, s.easeFactor, 0.0001);
        assertEquals(NOW + ONE_DAY, s.nextReviewAt);
    }

    @Test
    public void solvedEasily_growsIntervalAndEase() {
        Problem p = newProblem(2.5, 3, 2);
        SpacedRepetitionEngine.Schedule s =
            SpacedRepetitionEngine.next(p, ReviewResult.SOLVED_EASILY, NOW);

        assertEquals(2.65, s.easeFactor, 0.0001);
        // 3 * 2.65 ≈ 7.95 → rounds to 8
        assertEquals(8, s.intervalDays);
        assertEquals(3, s.consecutiveCorrect);
    }

    @Test
    public void solvedWithEffort_growsIntervalKeepsEase() {
        Problem p = newProblem(2.5, 3, 1);
        SpacedRepetitionEngine.Schedule s =
            SpacedRepetitionEngine.next(p, ReviewResult.SOLVED_WITH_EFFORT, NOW);

        assertEquals(2.5, s.easeFactor, 0.0001);
        assertEquals(8, s.intervalDays); // 3 * 2.5 = 7.5 → 8
        assertEquals(2, s.consecutiveCorrect);
    }

    @Test
    public void failed_resetsIntervalAndDecreasesEase() {
        Problem p = newProblem(2.5, 30, 5);
        SpacedRepetitionEngine.Schedule s =
            SpacedRepetitionEngine.next(p, ReviewResult.FAILED, NOW);

        assertEquals(2.3, s.easeFactor, 0.0001);
        assertEquals(1, s.intervalDays);
        assertEquals(0, s.consecutiveCorrect);
        assertEquals(NOW + ONE_DAY, s.nextReviewAt);
    }

    @Test
    public void failed_easeNeverGoesBelowFloor() {
        Problem p = newProblem(1.35, 5, 0);
        SpacedRepetitionEngine.Schedule s =
            SpacedRepetitionEngine.next(p, ReviewResult.FAILED, NOW);

        assertEquals(SpacedRepetitionEngine.MIN_EASE, s.easeFactor, 0.0001);
    }

    @Test
    public void interval_isCapped() {
        Problem p = newProblem(3.0, 100, 10);
        SpacedRepetitionEngine.Schedule s =
            SpacedRepetitionEngine.next(p, ReviewResult.SOLVED_EASILY, NOW);

        assertTrue("Interval should be capped to 180", s.intervalDays <= 180);
    }
}
