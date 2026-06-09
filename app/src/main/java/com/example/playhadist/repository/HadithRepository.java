package com.example.playhadist.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.playhadist.api.ApiService;
import com.example.playhadist.api.RetrofitClient;
import com.example.playhadist.database.AppDatabase;
import com.example.playhadist.database.HadithDao;
import com.example.playhadist.model.Category;
import com.example.playhadist.model.Hadith;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HadithRepository {
    private final HadithDao hadithDao;
    private final ApiService apiService;
    private final ExecutorService executorService;

    public HadithRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        hadithDao = db.hadithDao();
        executorService = Executors.newFixedThreadPool(4);
        apiService = RetrofitClient.getApiService();
    }

    public LiveData<List<Hadith>> getHadithsByKitab(int kitabId) {
        return hadithDao.getHadithsByKitab(kitabId);
    }

    public void fetchHadiths(String tableName, int kitabId) {
        apiService.getHadiths(tableName, kitabId).enqueue(new Callback<List<Hadith>>() {
            @Override
            public void onResponse(Call<List<Hadith>> call, Response<List<Hadith>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    executorService.execute(() -> hadithDao.insertAll(response.body()));
                }
            }

            @Override
            public void onFailure(Call<List<Hadith>> call, Throwable t) {
                android.util.Log.e("Retrofit", "Gagal fetch hadiths: " + t.getMessage());
            }
        });
    }

    public void getCategories(Callback<List<Category>> callback) {
        apiService.getCategories().enqueue(callback);
    }
}
