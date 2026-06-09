package com.example.playhadist.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.playhadist.model.Hadith;

import java.util.List;

@Dao
public interface HadithDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Hadith> hadiths);

    @Query("SELECT * FROM hadiths WHERE id_kitab = :kitabId ORDER BY id ASC")
    LiveData<List<Hadith>> getHadithsByKitab(int kitabId);

    @Query("SELECT * FROM hadiths ORDER BY id ASC")
    LiveData<List<Hadith>> getAllHadiths();

    @Update
    void updateHadith(Hadith hadith);

    @Query("SELECT * FROM hadiths WHERE id = :id LIMIT 1")
    Hadith getHadithById(int id);
}
