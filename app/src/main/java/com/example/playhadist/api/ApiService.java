package com.example.playhadist.api;

import com.example.playhadist.model.Category;
import com.example.playhadist.model.Hadith;
import com.example.playhadist.model.UserProgress;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {
    @GET("get_hadiths.php")
    Call<List<Hadith>> getHadiths(
            @Query("table") String tableName,
            @Query("kitab_id") int kitabId
    );

    @GET("get_chapters.php")
    Call<List<String>> getChapters(@Query("table") String tableName);

    @GET("get_hadiths_by_chapter.php")
    Call<List<Hadith>> getHadithsByChapter(
            @Query("table") String tableName,
            @Query("chapter_name") String chapterName
    );

    @GET("get_hadiths_by_range.php")
    Call<List<Hadith>> getHadithsByRange(
            @Query("table") String tableName,
            @Query("chapter_name") String chapterName,
            @Query("start") int start,
            @Query("limit") int limit
    );

    @GET("get_hadith_count.php")
    Call<Integer> getHadithCount(
            @Query("table") String tableName,
            @Query("chapter_name") String chapterName
    );

    @GET("get_random_hadiths.php")
    Call<List<Hadith>> getRandomHadiths(@Query("limit") int limit);

    @GET("get_categories.php")
    Call<List<Category>> getCategories();

    @GET("get_user_progress.php")
    Call<UserProgress> getUserProgress(@Query("user_id") String userId);

    @POST("sync_progress.php")
    Call<Void> syncProgress(@Body UserProgress progress);

    @GET("get_leaderboard.php")
    Call<List<UserProgress>> getLeaderboard();

    @FormUrlEncoded
    @POST("register.php")
    Call<com.example.playhadist.model.RegisterResponse> register(
            @Field("username") String username,
            @Field("email") String email,
            @Field("password") String password,
            @Field("full_name") String fullName
    );

    @FormUrlEncoded
    @POST("login.php")
    Call<com.example.playhadist.model.LoginResponse> login(
            @Field("username") String username,
            @Field("password") String password
    );
}
