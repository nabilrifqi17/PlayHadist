package com.example.playhadist.ui.game;

import android.content.ClipData;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.playhadist.R;
import com.example.playhadist.databinding.ActivityGameBinding;
import com.example.playhadist.model.Hadith;
import com.example.playhadist.model.UserProgress;
import com.example.playhadist.repository.HadithRepository;
import com.example.playhadist.repository.UserRepository;
import com.example.playhadist.util.AudioPlayerManager;
import com.example.playhadist.util.SessionManager;
import com.google.android.flexbox.FlexboxLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GameActivity extends AppCompatActivity {

    private ActivityGameBinding binding;
    private HadithRepository hadithRepository;
    private UserRepository userRepository;
    private AudioPlayerManager audioPlayerManager;
    private SessionManager sessionManager;
    private String currentUserId;
    
    private List<Hadith> hadithList = new ArrayList<>();
    private int currentHadithIndex = 0;
    private List<String> originalPieces = new ArrayList<>();
    private String currentTableName;
    private String currentChapterName;
    private int startIndex;
    private int limit;
    private UserProgress currentProgress;
    private int hintsRemaining = 5;
    private boolean isMixedMode = false;
    private int correctAnswers = 0;
    private int totalXpEarned = 0;
    private int totalCoinsEarned = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        hadithRepository = new HadithRepository(getApplication());
        userRepository = new UserRepository(getApplication());
        audioPlayerManager = new AudioPlayerManager(this);
        sessionManager = new SessionManager(this);
        currentUserId = sessionManager.getUserId();

        currentTableName = getIntent().getStringExtra("TABLE_NAME");
        currentChapterName = getIntent().getStringExtra("CHAPTER_NAME");
        startIndex = getIntent().getIntExtra("START_INDEX", 0);
        limit = getIntent().getIntExtra("LIMIT", 10);
        isMixedMode = getIntent().getBooleanExtra("IS_MIXED_MODE", false);

        if (!isMixedMode && (currentTableName == null || currentChapterName == null)) {
            Toast.makeText(this, "Data Bab tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnHint.setOnClickListener(v -> useHint());
        binding.btnCheck.setOnClickListener(v -> checkResult());

        loadUserData();
        if (isMixedMode) loadMixedHadiths();
        else loadHadiths();
    }

    private void loadUserData() {
        userRepository.getUserProgress(currentUserId).observe(this, progress -> {
            this.currentProgress = progress;
            if (progress != null) {
                binding.tvGameHearts.setText(String.valueOf(progress.getHearts()));
                binding.tvGameCoins.setText(String.valueOf(progress.getCoins()));
            }
        });
    }

    private void loadMixedHadiths() {
        com.example.playhadist.api.RetrofitClient.getApiService().getRandomHadiths(limit)
                .enqueue(new Callback<List<Hadith>>() {
                    @Override
                    public void onResponse(Call<List<Hadith>> call, Response<List<Hadith>> response) {
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            hadithList = response.body();
                            setupCurrentLevel();
                        } else {
                            Toast.makeText(GameActivity.this, "Gagal memuat soal campuran", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Hadith>> call, Throwable t) {
                        Toast.makeText(GameActivity.this, "Koneksi bermasalah", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadHadiths() {
        com.example.playhadist.api.RetrofitClient.getApiService().getHadithsByRange(currentTableName, currentChapterName, startIndex, limit)
                .enqueue(new Callback<List<Hadith>>() {
                    @Override
                    public void onResponse(Call<List<Hadith>> call, Response<List<Hadith>> response) {
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            hadithList = response.body();
                            // Acak soal
                            Collections.shuffle(hadithList);
                            setupCurrentLevel();
                        } else {
                            Toast.makeText(GameActivity.this, "Tidak ada hadist di bab ini", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Hadith>> call, Throwable t) {
                        Toast.makeText(GameActivity.this, "Gagal memuat hadist", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setupCurrentLevel() {
        if (currentHadithIndex >= hadithList.size()) {
            showGameSummary();
            return;
        }

        Hadith current = hadithList.get(currentHadithIndex);
        binding.tvArabic.setText(current.getArab());
        
        if (current.getLatin() != null && !current.getLatin().isEmpty() && !current.getLatin().equalsIgnoreCase("null")) {
            binding.tvLatin.setVisibility(View.VISIBLE);
            binding.tvLatin.setText(current.getLatin());
        } else {
            binding.tvLatin.setVisibility(View.GONE);
        }
        
        // PASTIKAN TERJEMAHAN DITAMPILKAN
        if (current.getIndo() != null && !current.getIndo().isEmpty()) {
            binding.tvTranslation.setText(current.getIndo());
        } else {
            binding.tvTranslation.setText("Terjemahan tidak tersedia");
        }
        
        // Update header & footer info
        binding.tvQuestionProgress.setText("PERTANYAAN " + (currentHadithIndex + 1) + " / " + hadithList.size());
        
        String footer = isMixedMode ? "Tantangan Seluruh Kitab" : "hadist " + current.getBab();
        binding.tvGameSourceFooter.setText(footer);
        
        int progress = (int) (((float) (currentHadithIndex + 1) / hadithList.size()) * 100);
        binding.gameProgress.setProgress(progress);

        preparePieces(current.getArab());
    }

    private void showGameSummary() {
        Intent intent = new Intent(this, GameSummaryActivity.class);
        intent.putExtra("CORRECT_ANSWERS", correctAnswers);
        intent.putExtra("TOTAL_QUESTIONS", hadithList.size());
        intent.putExtra("XP_EARNED", totalXpEarned);
        intent.putExtra("COINS_EARNED", totalCoinsEarned);
        startActivity(intent);
        finish();
    }

    private void preparePieces(String arabicText) {
        String[] words = arabicText.split(" ");
        originalPieces.clear();
        
        int totalWords = words.length;
        int chunkCount = (totalWords <= 8) ? 3 : (totalWords <= 15) ? 4 : 5;
        int wordsPerChunk = (int) Math.ceil((double) totalWords / chunkCount);

        StringBuilder chunk = new StringBuilder();
        for (int i = 0; i < totalWords; i++) {
            chunk.append(words[i]).append(" ");
            if ((i + 1) % wordsPerChunk == 0 || i == totalWords - 1) {
                originalPieces.add(chunk.toString().trim());
                chunk = new StringBuilder();
            }
        }

        List<String> shuffled = new ArrayList<>(originalPieces);
        Collections.shuffle(shuffled);

        binding.dropZone.removeAllViews();
        binding.dragZone.removeAllViews();
        
        hintsRemaining = 5;
        updateHintButtonText();

        for (String piece : shuffled) {
            binding.dragZone.addView(createPieceTextView(piece));
        }
        setupDragZoneListeners();
    }

    private void updateHintButtonText() {
        binding.btnHint.setText("Hint (" + hintsRemaining + ")");
    }

    private TextView createPieceTextView(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setPadding(28, 16, 28, 16);
        tv.setBackgroundResource(R.drawable.bg_piece);
        tv.setTextColor(getResources().getColor(R.color.textPrimary));
        tv.setTextSize(18);
        tv.setElevation(4f);
        
        FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 8, 8, 8);
        tv.setLayoutParams(params);

        tv.setOnLongClickListener(v -> {
            ClipData data = ClipData.newPlainText("", "");
            View.DragShadowBuilder shadow = new View.DragShadowBuilder(v);
            v.startDragAndDrop(data, shadow, v, 0);
            v.setVisibility(View.INVISIBLE);
            return true;
        });

        tv.setOnClickListener(v -> {
            ViewGroup parent = (ViewGroup) v.getParent();
            parent.removeView(v);
            if (parent.getId() == R.id.dragZone) {
                binding.dropZone.addView(v);
            } else {
                binding.dragZone.addView(v);
            }
        });

        return tv;
    }

    private void setupDragZoneListeners() {
        View.OnDragListener dragListener = (v, event) -> {
            if (event.getAction() == DragEvent.ACTION_DROP) {
                View view = (View) event.getLocalState();
                ViewGroup owner = (ViewGroup) view.getParent();
                owner.removeView(view);
                ((FlexboxLayout) v).addView(view);
                view.setVisibility(View.VISIBLE);
            } else if (event.getAction() == DragEvent.ACTION_DRAG_ENDED) {
                View view = (View) event.getLocalState();
                view.post(() -> view.setVisibility(View.VISIBLE));
            }
            return true;
        };
        binding.dropZone.setOnDragListener(dragListener);
        binding.dragZone.setOnDragListener(dragListener);
    }

    private void useHint() {
        if (hintsRemaining <= 0) {
            Toast.makeText(this, "Hint habis!", Toast.LENGTH_SHORT).show();
            return;
        }

        int nextIndex = binding.dropZone.getChildCount();
        if (nextIndex < originalPieces.size()) {
            String correctText = originalPieces.get(nextIndex);
            for (int i = 0; i < binding.dragZone.getChildCount(); i++) {
                TextView tv = (TextView) binding.dragZone.getChildAt(i);
                if (tv.getText().toString().equals(correctText)) {
                    binding.dragZone.removeView(tv);
                    binding.dropZone.addView(tv);
                    hintsRemaining--;
                    updateHintButtonText();
                    break;
                }
            }
        }
    }

    private void checkResult() {
        int count = binding.dropZone.getChildCount();
        if (count < originalPieces.size()) {
            Toast.makeText(this, "Susun hadist sampai selesai!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean correct = true;
        for (int i = 0; i < count; i++) {
            TextView tv = (TextView) binding.dropZone.getChildAt(i);
            if (!tv.getText().toString().equals(originalPieces.get(i))) {
                correct = false;
                break;
            }
        }

        if (correct) {
            handleWin();
        } else {
            handleWrong();
        }
    }

    private void handleWin() {
        Toast.makeText(this, "Maa Shaa Allah! Benar.", Toast.LENGTH_SHORT).show();
        correctAnswers++; 
        int reward = isMixedMode ? 300 : 100;
        totalXpEarned += reward;
        totalCoinsEarned += reward;
        
        currentHadithIndex++;
        if (currentProgress != null) {
            currentProgress.setXp(currentProgress.getXp() + reward);
            currentProgress.setCoins(currentProgress.getCoins() + reward);
            userRepository.updateProgress(currentProgress);
        }
        setupCurrentLevel();
    }

    private void handleWrong() {
        if (currentProgress != null) {
            int currentHearts = currentProgress.getHearts();
            if (currentHearts > 0) {
                // Jika nyawa baru mulai berkurang dari penuh, catat waktunya
                if (currentHearts == 5) {
                    currentProgress.setLastHeartRefillTime(System.currentTimeMillis());
                }
                
                int newHearts = currentHearts - 1;
                currentProgress.setHearts(newHearts);
                
                // Update ke database (Lokal + Server via Repository)
                userRepository.updateProgress(currentProgress);
                
                // Update UI Header
                binding.tvGameHearts.setText(String.valueOf(newHearts));
                
                Toast.makeText(this, "Jawaban salah! Nyawa berkurang 1.", Toast.LENGTH_SHORT).show();

                if (newHearts <= 0) {
                    Toast.makeText(this, "Nyawa habis! Permainan berakhir.", Toast.LENGTH_LONG).show();
                    showGameSummary();
                    return;
                }
            }
        } else {
            Toast.makeText(this, "Masih salah! Coba lagi.", Toast.LENGTH_SHORT).show();
        }
        
        // Sesuai permintaan: Jika salah tetap lanjut ke soal berikutnya
        currentHadithIndex++;
        setupCurrentLevel();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        audioPlayerManager.stopAudio();
    }
}
