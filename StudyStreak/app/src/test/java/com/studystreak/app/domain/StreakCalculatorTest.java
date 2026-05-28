package com.studystreak.app.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class StreakCalculatorTest {

    private static final long ONE_DAY = 24L * 60 * 60 * 1000;
    private static final long TODAY_MILLIS = 1_700_000_000_000L;
    private static final long TODAY_BUCKET = TODAY_MILLIS / ONE_DAY;

    @Test
    public void empty_returnsZero() {
        StreakCalculator.StreakResult r =
            StreakCalculator.compute(Collections.emptyList(), TODAY_MILLIS);
        assertEquals(0, r.currentStreak);
        assertEquals(0, r.longestStreak);
    }

    @Test
    public void todayOnly_streakOne() {
        StreakCalculator.StreakResult r =
            StreakCalculator.compute(Collections.singletonList(TODAY_BUCKET), TODAY_MILLIS);
        assertEquals(1, r.currentStreak);
        assertEquals(1, r.longestStreak);
    }

    @Test
    public void threeConsecutiveDaysIncludingToday_streakThree() {
        List<Long> days = Arrays.asList(
            TODAY_BUCKET,
            TODAY_BUCKET - 1,
            TODAY_BUCKET - 2);
        StreakCalculator.StreakResult r = StreakCalculator.compute(days, TODAY_MILLIS);
        assertEquals(3, r.currentStreak);
        assertEquals(3, r.longestStreak);
    }

    @Test
    public void streakHoldsIfYesterdayLoggedButNotToday() {
        List<Long> days = Arrays.asList(
            TODAY_BUCKET - 1,
            TODAY_BUCKET - 2);
        StreakCalculator.StreakResult r = StreakCalculator.compute(days, TODAY_MILLIS);
        assertEquals(2, r.currentStreak);
    }

    @Test
    public void streakBreaksIfTwoDaysSkipped() {
        List<Long> days = Arrays.asList(
            TODAY_BUCKET - 3,
            TODAY_BUCKET - 4);
        StreakCalculator.StreakResult r = StreakCalculator.compute(days, TODAY_MILLIS);
        assertEquals(0, r.currentStreak);
        assertEquals(2, r.longestStreak);
    }

    @Test
    public void longestStreak_acrossMultipleRuns() {
        List<Long> days = Arrays.asList(
            TODAY_BUCKET,
            TODAY_BUCKET - 1,
            // gap
            TODAY_BUCKET - 5,
            TODAY_BUCKET - 6,
            TODAY_BUCKET - 7,
            TODAY_BUCKET - 8);
        StreakCalculator.StreakResult r = StreakCalculator.compute(days, TODAY_MILLIS);
        assertEquals(2, r.currentStreak);
        assertEquals(4, r.longestStreak);
    }
}
