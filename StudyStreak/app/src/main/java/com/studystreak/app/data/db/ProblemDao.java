package com.studystreak.app.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.studystreak.app.data.entity.Problem;

import java.util.List;

@Dao
public interface ProblemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Problem problem);

    @Update
    void update(Problem problem);

    @Delete
    void delete(Problem problem);

    @Query("SELECT * FROM problems ORDER BY firstSolvedAt DESC")
    LiveData<List<Problem>> observeAll();

    @Query("SELECT * FROM problems ORDER BY firstSolvedAt DESC")
    List<Problem> getAllSync();

    @Query("SELECT * FROM problems WHERE id = :id LIMIT 1")
    LiveData<Problem> observeById(long id);

    @Query("SELECT * FROM problems WHERE id = :id LIMIT 1")
    Problem getByIdSync(long id);

    @Query("SELECT * FROM problems WHERE nextReviewAt <= :now ORDER BY nextReviewAt ASC")
    LiveData<List<Problem>> observeDueForReview(long now);

    @Query("SELECT * FROM problems WHERE nextReviewAt <= :now ORDER BY nextReviewAt ASC")
    List<Problem> getDueSync(long now);

    @Query("SELECT COUNT(*) FROM problems WHERE nextReviewAt <= :now")
    LiveData<Integer> observeDueCount(long now);

    @Query("SELECT COUNT(*) FROM problems")
    LiveData<Integer> observeTotalCount();

    @Query("SELECT COUNT(*) FROM problems WHERE difficulty = 'EASY'")
    LiveData<Integer> observeEasyCount();

    @Query("SELECT COUNT(*) FROM problems WHERE difficulty = 'MEDIUM'")
    LiveData<Integer> observeMediumCount();

    @Query("SELECT COUNT(*) FROM problems WHERE difficulty = 'HARD'")
    LiveData<Integer> observeHardCount();

    @Query("SELECT topic, COUNT(*) AS count FROM problems GROUP BY topic ORDER BY count DESC")
    LiveData<List<TopicCount>> observeTopicBreakdown();

    @Query("SELECT * FROM problems WHERE title LIKE '%' || :query || '%' OR topic LIKE '%' || :query || '%' ORDER BY firstSolvedAt DESC")
    LiveData<List<Problem>> search(String query);
}
