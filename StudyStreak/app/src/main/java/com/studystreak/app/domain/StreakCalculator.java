package com.studystreak.app.domain;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Computes current streak (consecutive days ending today/yesterday with at least
 * one attempt) and longest streak from a list of "active day" buckets.
 *
 * A "day bucket" is floor(epochMillis / 86400000), i.e. the day index since epoch.
 */
public final class StreakCalculator {

    private static final long ONE_DAY_MILLIS = 24L * 60 * 60 * 1000;

    private StreakCalculator() {}

    public static StreakResult compute(List<Long> activeDayBuckets, long nowMillis) {
        if (activeDayBuckets == null || activeDayBuckets.isEmpty()) {
            return new StreakResult(0, 0);
        }

        Set<Long> active = new HashSet<>(activeDayBuckets);

        long today = nowMillis / ONE_DAY_MILLIS;

        // Current streak: walk back from today (or yesterday if user hasn't logged today yet)
        long anchor;
        if (active.contains(today))           anchor = today;
        else if (active.contains(today - 1))  anchor = today - 1;
        else                                  anchor = -1;

        int current = 0;
        if (anchor != -1) {
            long d = anchor;
            while (active.contains(d)) {
                current++;
                d--;
            }
        }

        // Longest streak: scan all active days
        int longest = 0;
        for (long day : active) {
            // start of a run
            if (!active.contains(day - 1)) {
                int run = 0;
                long d = day;
                while (active.contains(d)) {
                    run++;
                    d++;
                }
                if (run > longest) longest = run;
            }
        }

        return new StreakResult(current, longest);
    }

    public static final class StreakResult {
        public final int currentStreak;
        public final int longestStreak;
        public StreakResult(int currentStreak, int longestStreak) {
            this.currentStreak = currentStreak;
            this.longestStreak = longestStreak;
        }
    }
}
