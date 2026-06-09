package com.example.playhadist.ui.selection;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.playhadist.databinding.ActivityRangeSelectionBinding;
import com.example.playhadist.ui.game.GameActivity;
import com.example.playhadist.ui.study.StudyActivity;

import java.util.Locale;

public class RangeSelectionActivity extends AppCompatActivity {

    private ActivityRangeSelectionBinding binding;
    private String tableName;
    private String chapterName;
    private boolean isLearnMode;
    private boolean isMixedMode;
    private int selectedCount = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRangeSelectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        tableName = getIntent().getStringExtra("TABLE_NAME");
        chapterName = getIntent().getStringExtra("CHAPTER_NAME");
        String kitabName = getIntent().getStringExtra("KITAB_NAME");
        isLearnMode = getIntent().getBooleanExtra("IS_LEARN_MODE", false);
        isMixedMode = getIntent().getBooleanExtra("IS_MIXED_MODE", false);

        binding.toolbarRange.setTitle(isLearnMode ? "Mode Belajar" : "Persiapan Bermain");
        binding.toolbarRange.setNavigationOnClickListener(v -> finish());
        
        String title = isMixedMode ? "Seluruh Kitab" : (kitabName != null ? kitabName : chapterName);
        binding.tvSelectedChapter.setText(title);

        // Jika mode Belajar, kita tetap butuh milih jumlah/rentang tapi tampilannya disesuaikan
        if (isLearnMode) {
            binding.tvQuestionCount.setText("Tampilkan 20 Hadist");
            binding.btnStartGame.setText("MULAI BELAJAR");
        }

        binding.questionSlider.addOnChangeListener((slider, value, fromUser) -> {
            selectedCount = (int) value;
            String text = isLearnMode ? String.format(Locale.getDefault(), "Tampilkan %d Hadist", selectedCount) 
                                      : String.format(Locale.getDefault(), "%d Pertanyaan", selectedCount);
            binding.tvQuestionCount.setText(text);
        });

        binding.btnStartGame.setOnClickListener(v -> {
            if (isMixedMode || isLearnMode) {
                // Langsung start tanpa countdown untuk kenyamanan
                startToActivity();
            } else {
                startCountdown();
            }
        });
    }

    private void startCountdown() {
        binding.countdownOverlay.setVisibility(View.VISIBLE);
        new CountDownTimer(4000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) (millisUntilFinished / 1000);
                if (seconds > 0) {
                    binding.tvCountdown.setText(String.valueOf(seconds));
                } else {
                    binding.tvCountdown.setText("GO!");
                }
            }

            @Override
            public void onFinish() {
                startToActivity();
            }
        }.start();
    }

    private void startToActivity() {
        Intent intent;
        String kitabName = getIntent().getStringExtra("KITAB_NAME");
        
        if (isLearnMode) {
            intent = new Intent(this, StudyActivity.class);
            intent.putExtra("START_INDEX", 0);
            intent.putExtra("LIMIT", selectedCount); 
            intent.putExtra("KITAB_NAME", kitabName);
        } else {
            intent = new Intent(this, GameActivity.class);
            intent.putExtra("START_INDEX", 0);
            intent.putExtra("LIMIT", selectedCount);
            intent.putExtra("IS_MIXED_MODE", isMixedMode);
        }
        intent.putExtra("TABLE_NAME", tableName);
        intent.putExtra("CHAPTER_NAME", chapterName);
        startActivity(intent);
        finish();
    }
}
