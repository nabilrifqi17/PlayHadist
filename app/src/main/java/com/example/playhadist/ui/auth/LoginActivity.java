package com.example.playhadist.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.playhadist.database.AppDatabase;
import com.example.playhadist.database.UserDao;
import com.example.playhadist.databinding.ActivityLoginBinding;
import com.example.playhadist.model.User;
import com.example.playhadist.model.LoginResponse;
import com.example.playhadist.api.RetrofitClient;
import com.example.playhadist.ui.dashboard.DashboardActivity;
import com.example.playhadist.util.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private UserDao userDao;
    private SessionManager sessionManager;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userDao = AppDatabase.getDatabase(this).userDao();
        sessionManager = new SessionManager(this);

        binding.btnLogin.setOnClickListener(v -> {
            String username = binding.etEmail.getText().toString().trim(); 
            String password = binding.etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Mohon isi username dan password", Toast.LENGTH_SHORT).show();
                return;
            }

            binding.btnLogin.setEnabled(false);
            binding.btnLogin.setText("Masuk...");

            RetrofitClient.getApiService().login(username, password)
                    .enqueue(new Callback<LoginResponse>() {
                        @Override
                        public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                            binding.btnLogin.setEnabled(true);
                            binding.btnLogin.setText("Masuk");

                            if (response.isSuccessful() && response.body() != null) {
                                LoginResponse res = response.body();
                                if ("success".equals(res.getStatus()) && res.getUser() != null) {
                                    // Simpan ke local Room untuk backup offline
                                    executorService.execute(() -> {
                                        try {
                                            userDao.register(res.getUser());
                                            
                                            // Simpan session
                                            sessionManager.createLoginSession(
                                                    String.valueOf(res.getUser().getId()), 
                                                    res.getUser().getUsername()
                                            );

                                            runOnUiThread(() -> {
                                                Toast.makeText(LoginActivity.this, "Selamat Datang, " + res.getUser().getFullName(), Toast.LENGTH_SHORT).show();
                                                startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                                                finish();
                                            });
                                        } catch (Exception e) {
                                            runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Error Simpan Data: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                                        }
                                    });
                                } else {
                                    Toast.makeText(LoginActivity.this, res.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(LoginActivity.this, "Gagal menghubungi server", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<LoginResponse> call, Throwable t) {
                            binding.btnLogin.setEnabled(true);
                            binding.btnLogin.setText("Masuk");
                            Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        binding.tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }
}
