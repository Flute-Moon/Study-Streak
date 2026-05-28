package com.studystreak.app.data.db;

public class DayBucket {
    public long dayBucket;   // floor(epochMillis / 86400000)
    public int  count;
}
