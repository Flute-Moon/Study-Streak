package com.studystreak.app.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "attempts",
    foreignKeys = @ForeignKey(
        entity = Problem.class,
        parentColumns = "id",
        childColumns = "problemId",
        onDelete = ForeignKey.CASCADE),
    indices = { @Index("problemId"), @Index("attemptedAt") }
)
public class Attempt {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long problemId;

    public long attemptedAt;       // epoch millis

    @NonNull
    public ReviewResult result = ReviewResult.SOLVED_WITH_EFFORT;

    public int timeTakenSeconds;

    /** Default no-arg constructor — used by Room when materialising rows. */
    public Attempt() {}

    /**
     * Convenience constructor for in-app code.
     * Marked {@link Ignore} so Room doesn't see two equally-valid candidates
     * and picks the no-arg one explicitly.
     */
    @Ignore
    public Attempt(long problemId, long attemptedAt, @NonNull ReviewResult result, int timeTakenSeconds) {
        this.problemId = problemId;
        this.attemptedAt = attemptedAt;
        this.result = result;
        this.timeTakenSeconds = timeTakenSeconds;
    }
}
