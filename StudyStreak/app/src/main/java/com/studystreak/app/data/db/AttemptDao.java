package com.studystreak.app.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.studystreak.app.data.entity.Attempt;

import java.util.List;

@Dao
public interface AttemptDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Attempt attempt);

    @Query("SELECT * FROM attempts WHERE problemId = :problemId ORDER BY attemptedAt DESC")
    LiveData<List<Attempt>> observeForProblem(long problemId);

    /** Distinct days within the given range that had at least one attempt — used for streak calc. */
    @Query("SELECT DISTINCT (attemptedAt / 86400000) AS day FROM attempts WHERE attemptedAt >= :sinceMillis ORDER BY day DESC")
    List<Long> getActiveDaysSince(long sinceMillis);

    /** Number of attempts in the last `days` days, grouped by day, for the activity chart. */
    @Query("SELECT (attemptedAt / 86400000) AS dayBucket, COUNT(*) AS count FROM attempts WHERE attemptedAt >= :sinceMillis GROUP BY dayBucket ORDER BY dayBucket ASC")
    LiveData<List<DayBucket>> observeDailyActivity(long sinceMillis);

    /** Synchronous count of attempts in a time window — used by the goal worker. */
    @Query("SELECT COUNT(*) FROM attempts WHERE attemptedAt >= :sinceMillis")
    int countAttemptsSinceSync(long sinceMillis);

    /** Full-table dump for cloud sync (push all). */
    @Query("SELECT * FROM attempts")
    List<Attempt> getAllSync();
}
