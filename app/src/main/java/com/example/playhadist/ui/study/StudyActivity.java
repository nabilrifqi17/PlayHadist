package com.example.playhadist.ui.study;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.playhadist.databinding.ActivityStudyBinding;
import com.example.playhadist.databinding.ItemHadithStudyBinding;
import com.example.playhadist.model.Hadith;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudyActivity extends AppCompatActivity {

    private ActivityStudyBinding binding;
    private String tableName;
    private String chapterName;
    private String kitabName;
    private int startIndex;
    private int limit;
    private StudyAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        tableName = getIntent().getStringExtra("TABLE_NAME");
        chapterName = getIntent().getStringExtra("CHAPTER_NAME");
        kitabName = getIntent().getStringExtra("KITAB_NAME");
        startIndex = getIntent().getIntExtra("START_INDEX", 0);
        limit = getIntent().getIntExtra("LIMIT", 20);

        if (tableName == null || chapterName == null) {
            Toast.makeText(this, "Data Bab tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.toolbarStudy.setTitle(kitabName != null ? kitabName : chapterName);
        binding.toolbarStudy.setNavigationOnClickListener(v -> finish());
        
        setupRecyclerView();
        loadHadiths();
    }

    private void setupRecyclerView() {
        binding.rvStudy.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudyAdapter(startIndex, kitabName);
        binding.rvStudy.setAdapter(adapter);
    }

    private void loadHadiths() {
        binding.progressBar.setVisibility(View.VISIBLE);
        com.example.playhadist.api.RetrofitClient.getApiService().getHadithsByRange(tableName, chapterName, startIndex, limit)
                .enqueue(new Callback<List<Hadith>>() {
                    @Override
                    public void onResponse(Call<List<Hadith>> call, Response<List<Hadith>> response) {
                        binding.progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            adapter.setHadiths(response.body());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Hadith>> call, Throwable t) {
                        binding.progressBar.setVisibility(View.GONE);
                        Toast.makeText(StudyActivity.this, "Gagal memuat hadist", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private static class StudyAdapter extends RecyclerView.Adapter<StudyAdapter.ViewHolder> {
        private List<Hadith> hadiths = new ArrayList<>();
        private final int baseIndex;
        private final String defaultKitabName;

        StudyAdapter(int baseIndex, String defaultKitabName) {
            this.baseIndex = baseIndex;
            this.defaultKitabName = defaultKitabName;
        }

        public void setHadiths(List<Hadith> hadiths) {
            this.hadiths = hadiths;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemHadithStudyBinding binding = ItemHadithStudyBinding.inflate(
                    android.view.LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Hadith h = hadiths.get(position);
            holder.binding.tvArabic.setText(h.getArab());
            
            if (h.getLatin() != null && !h.getLatin().isEmpty() && !h.getLatin().equalsIgnoreCase("null")) {
                holder.binding.tvLatin.setVisibility(View.VISIBLE);
                holder.binding.tvLatin.setText(h.getLatin());
            } else {
                holder.binding.tvLatin.setVisibility(View.GONE);
            }

            holder.binding.tvIndo.setText(h.getIndo());
            
            String meta = h.getBab();
            if (meta == null || meta.equalsIgnoreCase("null")) {
                meta = defaultKitabName != null ? defaultKitabName : "";
            }
            
            if (meta.isEmpty()) {
                holder.binding.tvStudyBab.setVisibility(View.GONE);
            } else {
                holder.binding.tvStudyBab.setVisibility(View.VISIBLE);
                holder.binding.tvStudyBab.setText(meta);
            }

            holder.binding.tvHadithNumber.setText(String.valueOf(baseIndex + position + 1));
        }

        @Override
        public int getItemCount() {
            return hadiths.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ItemHadithStudyBinding binding;
            ViewHolder(ItemHadithStudyBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
