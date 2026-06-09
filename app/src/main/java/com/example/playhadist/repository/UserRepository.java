package com.example.playhadist.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.playhadist.api.ApiService;
import com.example.playhadist.api.RetrofitClient;
import com.example.playhadist.database.AppDatabase;
import com.example.playhadist.database.UserProgressDao;
import com.example.playhadist.model.UserProgress;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserRepository {
    private final UserProgressDao userProgressDao;
    private final ApiService apiService;
    private final ExecutorService executorService;
    public static final String LOCAL_USER_ID = "local_user_01";

    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        userProgressDao = db.userProgressDao();
        executorService = Executors.newFixedThreadPool(4);
        apiService = RetrofitClient.getApiService();
    }

    public LiveData<UserProgress> getUserProgress(String userId) {
        // Fetch from local Room (Single Source of Truth)
        return userProgressDao.getUserProgress(userId);
    }

    public void syncWithServer(String userId) {
        apiService.getUserProgress(userId).enqueue(new Callback<UserProgress>() {
            @Override
            public void onResponse(Call<UserProgress> call, Response<UserProgress> response) {
                if (response.isSuccessful() && response.body() != null) {
                    executorService.execute(() -> {
                        userProgressDao.insert(response.body());
                    });
                }
            }

            @Override
            public void onFailure(Call<UserProgress> call, Throwable t) {
                // Handle failure
            }
        });
    }

    public void updateProgress(UserProgress progress) {
        executorService.execute(() -> {
            userProgressDao.update(progress);
            // Also sync to server
            apiService.syncProgress(progress).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    // Synced
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    // Will retry later or handle error
                }
            });
        });
    }

    public void getLeaderboard(Callback<List<UserProgress>> callback) {
        apiService.getLeaderboard().enqueue(callback);
    }

    public void createInitialProgress(String userId, String displayName) {
        executorService.execute(() -> {
            UserProgress newUser = new UserProgress();
            newUser.setUserId(userId);
            newUser.setDisplayName(displayName);
            newUser.setLevel(1);
            newUser.setXp(0);
            newUser.setHearts(5);
            newUser.setCoins(100); // Bonus awal
            newUser.setCurrentStreak(0);
            newUser.setCurrentRank("Pencari Ilmu");
            newUser.setLastHeartRefillTime(System.currentTimeMillis());
            userProgressDao.insert(newUser);
        });
    }

    public void ensureLocalUserExists() {
        // This method can be deprecated or used for guest login
    }

    public void addXp(String userId, int xpAmount) {
        executorService.execute(() -> {
            UserProgress progress = userProgressDao.getUserProgressSync(userId);
            if (progress != null) {
                progress.setXp(progress.getXp() + xpAmount);
                // Simple level up logic: every 1000 XP
                int newLevel = (int) (progress.getXp() / 1000) + 1;
                if (newLevel > progress.getLevel()) {
                    progress.setLevel(newLevel);
                    updateRank(progress);
                }
                updateProgress(progress);
            }
        });
    }

    public void checkHeartRefill(String userId) {
        executorService.execute(() -> {
            UserProgress progress = userProgressDao.getUserProgressSync(userId);
            if (progress != null && progress.getHearts() < 5) {
                long currentTime = System.currentTimeMillis();
                long lastRefill = progress.getLastHeartRefillTime();
                long diff = currentTime - lastRefill;
                long refillInterval = 10 * 60 * 1000; // 10 Minutes

                if (diff >= refillInterval) {
                    int heartsToAdd = (int) (diff / refillInterval);
                    int newHearts = Math.min(5, progress.getHearts() + heartsToAdd);
                    progress.setHearts(newHearts);
                    // Update refill time to either current or properly incremented
                    progress.setLastHeartRefillTime(lastRefill + (heartsToAdd * refillInterval));
                    updateProgress(progress);
                }
            }
        });
    }

    private void updateRank(UserProgress progress) {
        int level = progress.getLevel();
        String rank = "Pencari Ilmu";
        if (level >= 5) rank = "Penuntut Ilmu";
        if (level >= 10) rank = "Santri Pemula";
        if (level >= 20) rank = "Santri Madya";
        if (level >= 30) rank = "Penghafal Hadist";
        if (level >= 50) rank = "Ahli Hadist";
        if (level >= 100) rank = "Ulama Digital";
        progress.setCurrentRank(rank);
    }
}
