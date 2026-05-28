package com.studystreak.app.data.db;

import androidx.room.TypeConverter;

import com.studystreak.app.data.entity.Difficulty;
import com.studystreak.app.data.entity.Platform;
import com.studystreak.app.data.entity.ReviewResult;

/** Stores enums as strings so values can be added later without DB migrations. */
public class Converters {

    @TypeConverter
    public static String fromDifficulty(Difficulty d) { return d == null ? null : d.name(); }
    @TypeConverter
    public static Difficulty toDifficulty(String s)   { return s == null ? null : Difficulty.valueOf(s); }

    @TypeConverter
    public static String fromPlatform(Platform p)     { return p == null ? null : p.name(); }
    @TypeConverter
    public static Platform toPlatform(String s)       { return s == null ? null : Platform.valueOf(s); }

    @TypeConverter
    public static String fromReviewResult(ReviewResult r) { return r == null ? null : r.name(); }
    @TypeConverter
    public static ReviewResult toReviewResult(String s)   { return s == null ? null : ReviewResult.valueOf(s); }
}
