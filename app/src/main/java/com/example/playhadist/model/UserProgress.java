package com.example.playhadist.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_progress")
public class UserProgress {
    @PrimaryKey
    @NonNull
    private String userId; // Firebase UID
    private String displayName;
    private int level;
    private long xp;
    private long points;
    private int hearts;
    private long lastHeartRefillTime;
    private int coins;
    private int currentStreak;
    private long lastPlayDate;
    private int maxCombo;
    private String currentRank;

    public UserProgress() {
        this.userId = ""; // Initialize to avoid potential issues, though Room will set it
        this.displayName = "";
        this.level = 1;
        this.xp = 0;
        this.points = 0;
        this.hearts = 5;
        this.lastHeartRefillTime = System.currentTimeMillis();
        this.coins = 0;
        this.currentStreak = 0;
        this.maxCombo = 0;
        this.currentRank = "Pencari Ilmu";
    }

    // Getters and Setters
    @NonNull
    public String getUserId() { return userId; }
    public void setUserId(@NonNull String userId) { this.userId = userId; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public long getXp() { return xp; }
    public void setXp(long xp) { this.xp = xp; }
    public long getPoints() { return points; }
    public void setPoints(long points) { this.points = points; }
    public int getHearts() { return hearts; }
    public void setHearts(int hearts) { this.hearts = hearts; }
    public long getLastHeartRefillTime() { return lastHeartRefillTime; }
    public void setLastHeartRefillTime(long lastHeartRefillTime) { this.lastHeartRefillTime = lastHeartRefillTime; }
    public int getCoins() { return coins; }
    public void setCoins(int coins) { this.coins = coins; }
    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }
    public long getLastPlayDate() { return lastPlayDate; }
    public void setLastPlayDate(long lastPlayDate) { this.lastPlayDate = lastPlayDate; }
    public int getMaxCombo() { return maxCombo; }
    public void setMaxCombo(int maxCombo) { this.maxCombo = maxCombo; }
    public String getCurrentRank() { return currentRank; }
    public void setCurrentRank(String currentRank) { this.currentRank = currentRank; }
}
