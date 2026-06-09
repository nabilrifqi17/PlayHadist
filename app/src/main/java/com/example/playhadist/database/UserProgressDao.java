package com.example.playhadist.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.playhadist.model.UserProgress;

@Dao
public interface UserProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserProgress userProgress);

    @Update
    void update(UserProgress userProgress);

    @Query("SELECT * FROM user_progress WHERE userId = :userId LIMIT 1")
    LiveData<UserProgress> getUserProgress(String userId);
    
    @Query("SELECT * FROM user_progress WHERE userId = :userId LIMIT 1")
    UserProgress getUserProgressSync(String userId);
}
