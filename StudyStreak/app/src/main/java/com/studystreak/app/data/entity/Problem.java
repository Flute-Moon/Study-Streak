package com.studystreak.app.data.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "problems")
public class Problem {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String title = "";

    @Nullable
    public String url;

    @NonNull
    public Platform platform = Platform.LEETCODE;

    @NonNull
    public Difficulty difficulty = Difficulty.MEDIUM;

    @NonNull
    public String topic = "";          // e.g. "Arrays", "DP", "Graphs"

    @Nullable
    public String companyTags;         // comma separated, e.g. "Amazon, Google"

    @Nullable
    public String notes;               // your approach / observations

    public long firstSolvedAt;         // epoch millis
    public long lastReviewedAt;        // epoch millis
    public long nextReviewAt;          // epoch millis (the SR scheduling target)

    public double easeFactor = 2.5;
    public int    intervalDays = 1;
    public int    consecutiveCorrect = 0;
    public int    totalAttempts = 0;

    public Problem() {}

    /** Convenience getters/setters so Room and adapters can use either style */
    public long   getId()                  { return id; }
    public String getTitle()               { return title; }
    public String getUrl()                 { return url; }
    public Platform getPlatform()          { return platform; }
    public Difficulty getDifficulty()      { return difficulty; }
    public String getTopic()               { return topic; }
    public String getCompanyTags()         { return companyTags; }
    public String getNotes()               { return notes; }
    public long   getFirstSolvedAt()       { return firstSolvedAt; }
    public long   getLastReviewedAt()      { return lastReviewedAt; }
    public long   getNextReviewAt()        { return nextReviewAt; }
    public double getEaseFactor()          { return easeFactor; }
    public int    getIntervalDays()        { return intervalDays; }
    public int    getConsecutiveCorrect()  { return consecutiveCorrect; }
    public int    getTotalAttempts()       { return totalAttempts; }
}
