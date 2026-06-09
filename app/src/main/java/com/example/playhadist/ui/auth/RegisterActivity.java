package com.example.playhadist.ui.auth;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.playhadist.database.AppDatabase;
import com.example.playhadist.database.UserDao;
import com.example.playhadist.databinding.ActivityRegisterBinding;
import com.example.playhadist.model.User;
import com.example.playhadist.model.RegisterResponse;
import com.example.playhadist.api.RetrofitClient;
import com.example.playhadist.repository.UserRepository;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private UserDao userDao;
    private UserRepository userRepository;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userDao = AppDatabase.getDatabase(this).userDao();
        userRepository = new UserRepository(getApplication());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.tvLogin.setOnClickListener(v -> finish());

        binding.btnRegister.setOnClickListener(v -> {
            String fullName = binding.etFullName.getText().toString().trim();
            String username = binding.etUsername.getText().toString().trim();
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();

            if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Mohon lengkapi semua data", Toast.LENGTH_SHORT).show();
                return;
            }

            // Kirim ke server MySQL
            registerToServer(fullName, username, email, password);
        });
    }

    private void registerToServer(String fullName, String username, String email, String password) {
        binding.btnRegister.setEnabled(false);
        binding.btnRegister.setText("Mendaftarkan...");

        RetrofitClient.getApiService().register(username, email, password, fullName)
                .enqueue(new Callback<RegisterResponse>() {
                    @Override
                    public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                        binding.btnRegister.setEnabled(true);
                        binding.btnRegister.setText("DAFTAR SEKARANG");

                        if (response.isSuccessful() && response.body() != null) {
                            RegisterResponse res = response.body();
                            if ("success".equals(res.getStatus())) {
                                // Berhasil di server, simpan juga di local Room untuk offline access
                                executorService.execute(() -> {
                                    User newUser = new User(username, email, password, fullName);
                                    newUser.setId(res.getUserId());
                                    userDao.register(newUser);
                                    userRepository.createInitialProgress(String.valueOf(res.getUserId()), fullName);
                                });

                                Toast.makeText(RegisterActivity.this, "Registrasi Berhasil! Silakan Masuk", Toast.LENGTH_LONG).show();
                                finish();
                            } else {
                                Toast.makeText(RegisterActivity.this, res.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(RegisterActivity.this, "Gagal menghubungi server", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<RegisterResponse> call, Throwable t) {
                        binding.btnRegister.setEnabled(true);
                        binding.btnRegister.setText("DAFTAR SEKARANG");
                        Toast.makeText(RegisterActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
