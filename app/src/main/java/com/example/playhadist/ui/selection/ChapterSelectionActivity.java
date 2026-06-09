package com.example.playhadist.ui.selection;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.playhadist.R;
import com.example.playhadist.api.RetrofitClient;
import com.example.playhadist.databinding.ActivityChapterSelectionBinding;
import com.example.playhadist.ui.game.GameActivity;
import com.example.playhadist.ui.study.StudyActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChapterSelectionActivity extends AppCompatActivity {

    private ActivityChapterSelectionBinding binding;
    private String tableName;
    private String kitabName;
    private boolean isLearnMode;
    private ChapterAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            binding = ActivityChapterSelectionBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            tableName = getIntent().getStringExtra("TABLE_NAME");
            kitabName = getIntent().getStringExtra("KITAB_NAME");
            isLearnMode = getIntent().getBooleanExtra("IS_LEARN_MODE", false);

            if (tableName == null || tableName.isEmpty()) {
                Toast.makeText(this, "Error: Nama tabel tidak ditemukan", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            binding.toolbarChapters.setTitle(kitabName != null ? kitabName : "Pilih Bab");
            binding.toolbarChapters.setNavigationOnClickListener(v -> finish());

            setupRecyclerView();
            loadChapters();
        } catch (Exception e) {
            android.util.Log.e("ChapterSelection", "Crash in onCreate", e);
            Toast.makeText(this, "Terjadi kesalahan saat membuka bab", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupRecyclerView() {
        binding.rvChapters.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ChapterAdapter(new ArrayList<>(), chapter -> {
            if (isLearnMode) {
                // Sesuai permintaan: Mode Belajar diarahkan ke Cicil Hadist (List Range)
                Intent intent = new Intent(this, StudyRangeSelectionActivity.class);
                intent.putExtra("TABLE_NAME", tableName);
                intent.putExtra("CHAPTER_NAME", chapter);
                intent.putExtra("KITAB_NAME", kitabName);
                startActivity(intent);
            } else {
                Intent intent = new Intent(this, RangeSelectionActivity.class);
                intent.putExtra("TABLE_NAME", tableName);
                intent.putExtra("CHAPTER_NAME", chapter);
                intent.putExtra("IS_LEARN_MODE", isLearnMode);
                intent.putExtra("KITAB_NAME", kitabName);
                startActivity(intent);
            }
        });
        binding.rvChapters.setAdapter(adapter);
    }

    private void loadChapters() {
        binding.progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getApiService().getChapters(tableName).enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<String> chapterList = response.body();
                    if (chapterList.isEmpty()) {
                        Toast.makeText(ChapterSelectionActivity.this, "Tidak ada Bab ditemukan di tabel ini", Toast.LENGTH_LONG).show();
                    } else {
                        adapter.updateList(chapterList);
                    }
                } else {
                    Toast.makeText(ChapterSelectionActivity.this, "Server Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(ChapterSelectionActivity.this, "Koneksi bermasalah", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static class ChapterAdapter extends RecyclerView.Adapter<ChapterAdapter.ViewHolder> {
        private List<String> chapters;
        private OnChapterClickListener listener;

        interface OnChapterClickListener {
            void onChapterClick(String chapter);
        }

        ChapterAdapter(List<String> chapters, OnChapterClickListener listener) {
            this.chapters = chapters;
            this.listener = listener;
        }

        void updateList(List<String> newList) {
            this.chapters = newList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            com.example.playhadist.databinding.ItemChapterBinding itemBinding = 
                com.example.playhadist.databinding.ItemChapterBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String chapter = chapters.get(position);
            holder.binding.tvChapterName.setText(chapter);
            holder.binding.tvChapterNumber.setText(String.valueOf(position + 1));
            holder.binding.getRoot().setOnClickListener(v -> listener.onChapterClick(chapter));
        }

        @Override
        public int getItemCount() {
            return chapters.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            com.example.playhadist.databinding.ItemChapterBinding binding;
            ViewHolder(com.example.playhadist.databinding.ItemChapterBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
