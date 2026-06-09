package com.example.playhadist.ui.game;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.playhadist.databinding.ActivityGameSummaryBinding;
import com.example.playhadist.util.AudioPlayerManager;

import java.util.Locale;

public class GameSummaryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityGameSummaryBinding binding = ActivityGameSummaryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        int correct = getIntent().getIntExtra("CORRECT_ANSWERS", 0);
        int total = getIntent().getIntExtra("TOTAL_QUESTIONS", 0);
        int xp = getIntent().getIntExtra("XP_EARNED", 0);
        int coins = getIntent().getIntExtra("COINS_EARNED", 0);

        binding.tvSummaryScore.setText(String.format(Locale.getDefault(), "%d / %d", correct, total));
        binding.tvSummaryXp.setText(String.format(Locale.getDefault(), "+%d", xp));
        binding.tvSummaryCoins.setText(String.format(Locale.getDefault(), "+%d", coins));

        AudioPlayerManager audioPlayerManager = new AudioPlayerManager(this);
        audioPlayerManager.playSuccessSound();

        binding.btnFinishSummary.setOnClickListener(v -> finish());
    }
}
