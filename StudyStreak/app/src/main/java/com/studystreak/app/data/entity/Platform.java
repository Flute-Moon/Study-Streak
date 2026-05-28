package com.studystreak.app.data.entity;

public enum Platform {
    LEETCODE,
    GFG,
    CODEFORCES,
    HACKERRANK,
    CODECHEF,
    OTHER;

    public String displayName() {
        switch (this) {
            case LEETCODE:    return "LeetCode";
            case GFG:         return "GeeksforGeeks";
            case CODEFORCES:  return "Codeforces";
            case HACKERRANK:  return "HackerRank";
            case CODECHEF:    return "CodeChef";
            default:          return "Other";
        }
    }
}
