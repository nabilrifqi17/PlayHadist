package com.example.playhadist.ui.selection;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.playhadist.api.RetrofitClient;
import com.example.playhadist.databinding.ActivityStudyRangeSelectionBinding;
import com.example.playhadist.databinding.ItemChapterBinding;
import com.example.playhadist.ui.study.StudyActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudyRangeSelectionActivity extends AppCompatActivity {

    private ActivityStudyRangeSelectionBinding binding;
    private String tableName;
    private String chapterName;
    private String kitabName;
    private RangeAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudyRangeSelectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        tableName = getIntent().getStringExtra("TABLE_NAME");
        chapterName = getIntent().getStringExtra("CHAPTER_NAME");
        kitabName = getIntent().getStringExtra("KITAB_NAME");

        binding.toolbarStudyRange.setTitle(chapterName != null ? chapterName : "Pilih Rentang");
        binding.toolbarStudyRange.setNavigationOnClickListener(v -> finish());

        setupRecyclerView();
        loadHadithCount();
    }

    private void setupRecyclerView() {
        binding.rvStudyRanges.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RangeAdapter(new ArrayList<>(), range -> {
            Intent intent = new Intent(this, StudyActivity.class);
            intent.putExtra("TABLE_NAME", tableName);
            intent.putExtra("CHAPTER_NAME", chapterName);
            intent.putExtra("KITAB_NAME", kitabName);
            intent.putExtra("START_INDEX", range.start);
            intent.putExtra("LIMIT", range.limit);
            startActivity(intent);
        });
        binding.rvStudyRanges.setAdapter(adapter);
    }

    private void loadHadithCount() {
        binding.progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getApiService().getHadithCount(tableName, chapterName).enqueue(new Callback<Integer>() {
            @Override
            public void onResponse(Call<Integer> call, Response<Integer> response) {
                if (response.isSuccessful() && response.body() != null) {
                    binding.progressBar.setVisibility(View.GONE);
                    int count = response.body();
                    generateRanges(count);
                } else {
                    // Fallback to counting manually
                    loadHadithCountFallback();
                }
            }

            @Override
            public void onFailure(Call<Integer> call, Throwable t) {
                // Fallback to counting manually
                loadHadithCountFallback();
            }
        });
    }

    private void loadHadithCountFallback() {
        RetrofitClient.getApiService().getHadithsByChapter(tableName, chapterName).enqueue(new Callback<List<com.example.playhadist.model.Hadith>>() {
            @Override
            public void onResponse(Call<List<com.example.playhadist.model.Hadith>> call, Response<List<com.example.playhadist.model.Hadith>> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    generateRanges(response.body().size());
                } else {
                    Toast.makeText(StudyRangeSelectionActivity.this, "Gagal mengambil data hadist", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<com.example.playhadist.model.Hadith>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(StudyRangeSelectionActivity.this, "Koneksi bermasalah", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void generateRanges(int total) {
        List<HadithRange> ranges = new ArrayList<>();
        int chunkSize = 20;
        for (int i = 0; i < total; i += chunkSize) {
            int end = Math.min(i + chunkSize, total);
            ranges.add(new HadithRange(i, chunkSize, i + 1, end));
        }
        adapter.updateList(ranges);
    }

    private static class HadithRange {
        int start;
        int limit;
        int displayStart;
        int displayEnd;

        HadithRange(int start, int limit, int displayStart, int displayEnd) {
            this.start = start;
            this.limit = limit;
            this.displayStart = displayStart;
            this.displayEnd = displayEnd;
        }
    }

    private static class RangeAdapter extends RecyclerView.Adapter<RangeAdapter.ViewHolder> {
        private List<HadithRange> ranges;
        private OnRangeClickListener listener;

        interface OnRangeClickListener {
            void onRangeClick(HadithRange range);
        }

        RangeAdapter(List<HadithRange> ranges, OnRangeClickListener listener) {
            this.ranges = ranges;
            this.listener = listener;
        }

        void updateList(List<HadithRange> newList) {
            this.ranges = newList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemChapterBinding itemBinding = ItemChapterBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            HadithRange range = ranges.get(position);
            holder.binding.tvChapterName.setText("Hadist " + range.displayStart + " - " + range.displayEnd);
            holder.binding.tvChapterNumber.setText(String.valueOf(position + 1));
            holder.binding.getRoot().setOnClickListener(v -> listener.onRangeClick(range));
        }

        @Override
        public int getItemCount() {
            return ranges.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ItemChapterBinding binding;
            ViewHolder(ItemChapterBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
