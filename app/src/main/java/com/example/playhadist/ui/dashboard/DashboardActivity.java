package com.example.playhadist.ui.dashboard;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.playhadist.R;
import com.example.playhadist.databinding.ActivityDashboardBinding;
import com.example.playhadist.repository.UserRepository;

public class DashboardActivity extends AppCompatActivity {

    private ActivityDashboardBinding binding;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userRepository = new UserRepository(getApplication());
        userRepository.ensureLocalUserExists();
        userRepository.syncWithServer(UserRepository.LOCAL_USER_ID);

        setupViewPager();
        setupBottomNavigation();
    }

    private void setupViewPager() {
        DashboardPagerAdapter adapter = new DashboardPagerAdapter(this);
        binding.viewPager.setAdapter(adapter);
        
        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (position == 0) binding.bottomNavigation.setSelectedItemId(R.id.nav_play);
                else if (position == 1) binding.bottomNavigation.setSelectedItemId(R.id.nav_learn);
                else if (position == 2) binding.bottomNavigation.setSelectedItemId(R.id.nav_profile);
            }
        });
    }

    private void setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_play) {
                binding.viewPager.setCurrentItem(0);
                return true;
            } else if (itemId == R.id.nav_learn) {
                binding.viewPager.setCurrentItem(1);
                return true;
            } else if (itemId == R.id.nav_profile) {
                binding.viewPager.setCurrentItem(2);
                return true;
            }
            return false;
        });
    }
}
