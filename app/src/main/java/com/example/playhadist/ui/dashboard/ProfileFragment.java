package com.example.playhadist.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.playhadist.R;
import com.example.playhadist.databinding.FragmentProfileBinding;
import com.example.playhadist.repository.UserRepository;
import com.example.playhadist.ui.auth.LoginActivity;
import com.example.playhadist.util.SessionManager;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private SessionManager sessionManager;
    private UserRepository userRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = new SessionManager(requireContext());
        userRepository = new UserRepository(requireActivity().getApplication());

        loadUserData();

        binding.btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        binding.btnLeaderboard.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), com.example.playhadist.ui.leaderboard.LeaderboardActivity.class));
        });

        binding.btnAbout.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), com.example.playhadist.ui.dashboard.AboutActivity.class));
        });
    }

    private void loadUserData() {
        String uidStr = sessionManager.getUserId();
        if (uidStr == null) return;
        
        int uid = Integer.parseInt(uidStr);

        // Fetch User Data from local Room (users table) for the official name
        executorService.execute(() -> {
            com.example.playhadist.model.User user = com.example.playhadist.database.AppDatabase.getDatabase(requireContext()).userDao().getUserById(uid);
            if (user != null) {
                requireActivity().runOnUiThread(() -> {
                    binding.tvProfileName.setText(user.getFullName());
                    binding.tvProfileUsername.setText("@" + user.getUsername());
                });
            }
        });

        userRepository.getUserProgress(uidStr).observe(getViewLifecycleOwner(), progress -> {
            if (progress != null) {
                // If we have UserProgress, we can also use display name, but Full Name from users table is more official
                if (binding.tvProfileName.getText().toString().equals("Nama Pengguna")) {
                    binding.tvProfileName.setText(progress.getDisplayName());
                }

                // Tampilkan Avatar yang sama dengan di Dashboard
                String avatarUrl = "https://api.dicebear.com/7.x/avataaars/png?seed=" + progress.getUserId() + 
                                   "&top[]=shortHair&top[]=shavedSides&top[]=hat&top[]=hijab";
                
                Glide.with(this)
                        .load(avatarUrl)
                        .placeholder(R.drawable.ic_launcher_background)
                        .circleCrop()
                        .into(binding.ivProfileLarge);
            } else {
                // If progress is missing, try to sync
                userRepository.syncWithServer(uidStr);
            }
        });
    }

    private final java.util.concurrent.ExecutorService executorService = java.util.concurrent.Executors.newSingleThreadExecutor();

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
