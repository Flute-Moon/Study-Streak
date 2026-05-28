package com.studystreak.app.domain;

import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.data.entity.ReviewResult;

/**
 * Simplified SM-2 (SuperMemo 2) algorithm.
 *
 * Each Problem carries an `easeFactor` (default 2.5) and `intervalDays`.
 * After re-solving a problem we adjust both based on how the user did:
 *
 *   SOLVED_EASILY        ease += 0.15, interval = interval * ease
 *   SOLVED_WITH_EFFORT   ease unchanged, interval = interval * ease
 *   FAILED               ease -= 0.20 (floor 1.3), interval reset to 1 day
 *
 * Result: a problem you keep getting right naturally drifts to longer
 * intervals (1 → 3 → 7 → 17 → 42 → 100 days), while problems you fail
 * snap back to tomorrow.
 *
 * Pure Java, no Android dependencies — fully unit-testable.
 */
public final class SpacedRepetitionEngine {

    public static final double MIN_EASE = 1.3;
    public static final double DEFAULT_EASE = 2.5;
    public static final int    INITIAL_INTERVAL_DAYS = 1;
    public static final int    MAX_INTERVAL_DAYS = 180;

    private static final long ONE_DAY_MILLIS = 24L * 60 * 60 * 1000;

    private SpacedRepetitionEngine() {}

    /**
     * Compute the next scheduling state.
     * @param problem  the problem just attempted (will NOT be mutated here)
     * @param result   how the attempt went
     * @param nowMillis current time in epoch millis (injected for testing)
     * @return new schedule values to apply to the problem
     */
    public static Schedule next(Problem problem, ReviewResult result, long nowMillis) {
        double ease       = problem.easeFactor <= 0 ? DEFAULT_EASE : problem.easeFactor;
        int    interval   = problem.intervalDays <= 0 ? INITIAL_INTERVAL_DAYS : problem.intervalDays;
        int    streakOk   = problem.consecutiveCorrect;

        switch (result) {
            case SOLVED_EASILY:
                ease    += 0.15;
                interval = (int) Math.round(interval * ease);
                streakOk++;
                break;

            case SOLVED_WITH_EFFORT:
                interval = (int) Math.round(interval * ease);
                streakOk++;
                break;

            case FAILED:
                ease     = Math.max(MIN_EASE, ease - 0.20);
                interval = INITIAL_INTERVAL_DAYS;
                streakOk = 0;
                break;
        }

        // Cap to prevent reviews drifting years out
        if (interval > MAX_INTERVAL_DAYS) interval = MAX_INTERVAL_DAYS;
        if (interval < 1) interval = 1;

        long nextReviewAt = nowMillis + interval * ONE_DAY_MILLIS;

        return new Schedule(ease, interval, nextReviewAt, streakOk);
    }

    /** Initial schedule for a brand-new problem (review tomorrow). */
    public static Schedule initial(long nowMillis) {
        return new Schedule(
            DEFAULT_EASE,
            INITIAL_INTERVAL_DAYS,
            nowMillis + INITIAL_INTERVAL_DAYS * ONE_DAY_MILLIS,
            0
        );
    }

    /** Immutable result of a scheduling computation. */
    public static final class Schedule {
        public final double easeFactor;
        public final int    intervalDays;
        public final long   nextReviewAt;
        public final int    consecutiveCorrect;

        public Schedule(double easeFactor, int intervalDays, long nextReviewAt, int consecutiveCorrect) {
            this.easeFactor = easeFactor;
            this.intervalDays = intervalDays;
            this.nextReviewAt = nextReviewAt;
            this.consecutiveCorrect = consecutiveCorrect;
        }
    }
}
