package com.example.playhadist.ui.leaderboard;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.playhadist.adapter.LeaderboardAdapter;
import com.example.playhadist.databinding.ActivityLeaderboardBinding;
import com.example.playhadist.model.UserProgress;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    private ActivityLeaderboardBinding binding;
    private LeaderboardAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLeaderboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupRecyclerView();
        binding.toolbarLeaderboard.setNavigationOnClickListener(v -> finish());
        
        binding.tabLeaderboard.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                loadDummyData(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        loadDummyData(0);
    }

    private void setupRecyclerView() {
        binding.rvLeaderboard.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LeaderboardAdapter(new ArrayList<>());
        binding.rvLeaderboard.setAdapter(adapter);
    }

    private void loadDummyData(int tabIndex) {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        // Simulating network delay
        binding.getRoot().postDelayed(() -> {
            binding.progressBar.setVisibility(View.GONE);
            List<UserProgress> dummyList = new ArrayList<>();
            
            String suffix = tabIndex == 0 ? " (Daily)" : (tabIndex == 1 ? " (Weekly)" : " (Monthly)");
            int basePoints = tabIndex == 0 ? 1500 : (tabIndex == 1 ? 8000 : 35000);

            // Top 3 for Podium
            updatePodium(tabIndex);

            // Others for List
            for (int i = 4; i <= 20; i++) {
                UserProgress up = new UserProgress();
                up.setDisplayName("User " + i + suffix);
                up.setPoints(basePoints - (i * 50));
                up.setLevel(5 + (i % 5));
                dummyList.add(up);
            }
            adapter.updateList(dummyList);
        }, 500);
    }

    private void updatePodium(int tabIndex) {
        String suffix = tabIndex == 0 ? " Daily" : (tabIndex == 1 ? " Weekly" : " Monthly");
        
        binding.tvName1.setText("Fatimah" + suffix);
        binding.tvScore1.setText(String.valueOf(tabIndex == 0 ? 2840 : (tabIndex == 1 ? 15400 : 65200)));
        
        binding.tvName2.setText("Ahmad" + suffix);
        binding.tvScore2.setText(String.valueOf(tabIndex == 0 ? 2150 : (tabIndex == 1 ? 12200 : 54100)));
        
        binding.tvName3.setText("Zaid" + suffix);
        binding.tvScore3.setText(String.valueOf(tabIndex == 0 ? 1920 : (tabIndex == 1 ? 10800 : 48900)));
    }
}
