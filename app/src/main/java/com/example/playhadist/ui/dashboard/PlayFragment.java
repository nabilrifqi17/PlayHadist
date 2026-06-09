package com.example.playhadist.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.playhadist.R;
import com.example.playhadist.adapter.CategoryAdapter;
import com.example.playhadist.databinding.FragmentPlayBinding;
import com.example.playhadist.model.Category;
import com.example.playhadist.model.UserProgress;
import com.example.playhadist.repository.HadithRepository;
import com.example.playhadist.repository.UserRepository;
import com.example.playhadist.ui.selection.ChapterSelectionActivity;
import com.example.playhadist.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlayFragment extends Fragment {

    private FragmentPlayBinding binding;
    private CategoryAdapter adapter;
    private HadithRepository hadithRepository;
    private UserRepository userRepository;
    private SessionManager sessionManager;
    private String currentUserId;
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPlayBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        hadithRepository = new HadithRepository(requireActivity().getApplication());
        userRepository = new UserRepository(requireActivity().getApplication());
        sessionManager = new SessionManager(requireContext());
        currentUserId = sessionManager.getUserId();

        setupRecyclerView();
        setupStatsIcons();
        observeUserProgress();
        loadCategories();
        startHeartTimer();

        // Klik kartu stats untuk info detail
        binding.cardUserStats.setOnClickListener(v -> showUserDetailDialog());
        binding.statHearts.getRoot().setOnClickListener(v -> showUserDetailDialog());
        binding.statStreak.getRoot().setOnClickListener(v -> showUserDetailDialog());
        binding.statCoins.getRoot().setOnClickListener(v -> showUserDetailDialog());
        
        // Klik foto profil dialihkan ke tab profil
        binding.ivProfile.setOnClickListener(v -> {
            if (getActivity() instanceof DashboardActivity) {
                androidx.viewpager2.widget.ViewPager2 vp = getActivity().findViewById(R.id.viewPager);
                if (vp != null) vp.setCurrentItem(2);
            }
        });

        // Klik Tantangan Gabungan
        binding.cardMixedChallenge.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), com.example.playhadist.ui.selection.RangeSelectionActivity.class);
            intent.putExtra("IS_MIXED_MODE", true);
            intent.putExtra("KITAB_NAME", "Tantangan Seluruh Kitab");
            startActivity(intent);
        });
    }

    private void showUserDetailDialog() {
        UserProgress p = userRepository.getUserProgress(currentUserId).getValue();
        if (p == null) return;

        long nextLevelXp = ((p.getXp() / 1000) + 1) * 1000;
        long neededXp = nextLevelXp - p.getXp();

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_user_info, null);
        TextView tvXpDetail = dialogView.findViewById(R.id.tvXpDetail);
        TextView tvTimerDetail = dialogView.findViewById(R.id.tvTimerDetail);
        
        tvXpDetail.setText(String.format(Locale.getDefault(), "XP Saat Ini: %d\nMenuju Level %d: %d XP lagi", 
                p.getXp(), p.getLevel() + 1, neededXp));
        
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .setPositiveButton("Tutup", null)
                .create();

        Runnable dialogRunnable = new Runnable() {
            @Override
            public void run() {
                if (!dialog.isShowing()) return;
                
                UserProgress current = userRepository.getUserProgress(currentUserId).getValue();
                if (current != null && current.getHearts() < 5) {
                    long nextRefill = current.getLastHeartRefillTime() + (10 * 60 * 1000);
                    long remaining = nextRefill - System.currentTimeMillis();
                    if (remaining > 0) {
                        int mins = (int) (remaining / 1000) / 60;
                        int secs = (int) (remaining / 1000) % 60;
                        tvTimerDetail.setText(String.format(Locale.getDefault(), "Hati bertambah dalam: %02d:%02d", mins, secs));
                    } else {
                        tvTimerDetail.setText("Memulihkan nyawa...");
                        userRepository.checkHeartRefill(currentUserId);
                    }
                } else {
                    tvTimerDetail.setText("Nyawa sudah penuh!");
                }
                timerHandler.postDelayed(this, 1000);
            }
        };
        
        dialog.setOnShowListener(d -> timerHandler.post(dialogRunnable));
        dialog.show();
    }

    private void setupRecyclerView() {
        binding.rvCategoriesPlay.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CategoryAdapter(new ArrayList<>(), this::startActivityForGame);
        binding.rvCategoriesPlay.setAdapter(adapter);
    }

    private void setupStatsIcons() {
        binding.statHearts.ivStatIcon.setImageResource(R.drawable.ic_heart);
        binding.statHearts.tvStatLabel.setText("Nyawa");
        binding.statStreak.ivStatIcon.setImageResource(R.drawable.ic_streak);
        binding.statStreak.tvStatLabel.setText("Streak");
        binding.statCoins.ivStatIcon.setImageResource(R.drawable.ic_coin);
        binding.statCoins.tvStatLabel.setText("Koin");
    }

    private void observeUserProgress() {
        userRepository.getUserProgress(currentUserId).observe(getViewLifecycleOwner(), progress -> {
            if (progress != null) {
                updateUI(progress);
            }
        });
    }

    private void updateUI(UserProgress progress) {
        if (binding == null) return;
        
        binding.tvUsername.setText(progress.getDisplayName());
        binding.tvRank.setText(progress.getCurrentRank());
        
        int level = (int) (progress.getXp() / 1000) + 1;
        long currentXpInLevel = progress.getXp() % 1000;
        
        binding.tvLevel.setText(String.format(Locale.getDefault(), "Level %d", level));
        binding.tvXp.setText(String.format(Locale.getDefault(), "%d / 1000 XP", currentXpInLevel));
        binding.xpProgress.setProgress((int) (currentXpInLevel / 10));
        
        binding.statHearts.tvStatValue.setText(String.valueOf(progress.getHearts()));
        binding.statStreak.tvStatValue.setText(String.valueOf(progress.getCurrentStreak()));
        binding.statCoins.tvStatValue.setText(String.valueOf(progress.getCoins()));

        // Tampilkan Avatar Islami secara acak berdasarkan UserId
        // Menggunakan DiceBear Avatars (style: 'avataaars' dengan opsi yang sopan)
        String avatarUrl = "https://api.dicebear.com/7.x/avataaars/png?seed=" + progress.getUserId() + 
                           "&top[]=shortHair&top[]=shavedSides&top[]=hat&top[]=hijab";
        
        Glide.with(this)
                .load(avatarUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .circleCrop()
                .into(binding.ivProfile);
    }

    private void startHeartTimer() {
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (binding == null || !isAdded()) return;
                
                userRepository.checkHeartRefill(currentUserId);
                
                UserProgress progress = userRepository.getUserProgress(currentUserId).getValue();
                if (progress != null && progress.getHearts() < 5) {
                    long refillInterval = 10 * 60 * 1000;
                    long nextRefill = progress.getLastHeartRefillTime() + refillInterval;
                    long remaining = nextRefill - System.currentTimeMillis();
                    
                    if (remaining > 0) {
                        int minutes = (int) (remaining / 1000) / 60;
                        int seconds = (int) (remaining / 1000) % 60;
                        binding.tvHeartTimerCard.setVisibility(View.VISIBLE);
                        binding.tvHeartTimerCard.setText(String.format(Locale.getDefault(), "Isi Hati: %02d:%02d", minutes, seconds));
                    } else {
                        userRepository.checkHeartRefill(currentUserId);
                    }
                } else {
                    binding.tvHeartTimerCard.setVisibility(View.GONE);
                }
                timerHandler.postDelayed(this, 1000);
            }
        };
        timerHandler.post(timerRunnable);
    }

    private void startActivityForGame(Category category) {
        if (getActivity() == null) return;
        
        Intent intent = new Intent(getActivity(), ChapterSelectionActivity.class);
        intent.putExtra("TABLE_NAME", category.getTableName());
        intent.putExtra("KITAB_NAME", category.getName());
        intent.putExtra("IS_LEARN_MODE", false);
        startActivity(intent);
    }

    private void loadCategories() {
        android.util.Log.d("PlayFragment", "Loading categories...");
        hadithRepository.getCategories(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    android.util.Log.d("PlayFragment", "Loaded " + response.body().size() + " categories");
                    adapter.updateCategories(response.body());
                } else {
                    android.util.Log.e("PlayFragment", "Failed to load categories: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                android.util.Log.e("PlayFragment", "Error loading categories", t);
                if (isAdded()) {
                    Toast.makeText(getContext(), "Gagal memuat kategori: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        timerHandler.removeCallbacks(timerRunnable);
        binding = null;
    }
}
