package com.example.medicinereminder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.medicinereminder.api.ApiClient;
import com.example.medicinereminder.api.ApiService;
import com.example.medicinereminder.models.AuthResponse;
import com.example.medicinereminder.models.LoginRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * LoginActivity.java — Login screen
 *
 * Flow:
 * 1. User enters email + password
 * 2. Retrofit sends POST /api/auth/login to backend
 * 3. Backend verifies credentials and returns JWT token
 * 4. Token is saved in SharedPreferences via SessionManager
 * 5. User is sent to MainActivity
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvSignupLink;
    private ProgressBar progressBar;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize session manager and Retrofit API service
        sessionManager = new SessionManager(this);
        apiService = ApiClient.getClient(sessionManager).create(ApiService.class);

        // Bind views
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvSignupLink = findViewById(R.id.tv_signup_link);
        progressBar = findViewById(R.id.progress_bar);

        // Login button click
        btnLogin.setOnClickListener(v -> attemptLogin());

        // Navigate to Signup screen
        tvSignupLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
        });
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // --- Basic Validation ---
        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            return;
        }

        // Show loading state
        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        // --- Make API Call ---
        LoginRequest request = new LoginRequest(email, password);
        Call<AuthResponse> call = apiService.login(request);

        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();

                    // ✅ Save token and user info to SharedPreferences
                    sessionManager.saveToken(authResponse.getToken());
                    if (authResponse.getUser() != null) {
                        sessionManager.saveUserInfo(
                                authResponse.getUser().getName(),
                                authResponse.getUser().getEmail());
                    }

                    Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                    // Navigate to main app — clear back stack so user can't go back to login
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);

                } else {
                    // Server returned an error (401 wrong password, etc.)
                    Toast.makeText(LoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);
                // Network error — backend not running, wrong URL, etc.
                Toast.makeText(LoginActivity.this,
                        "Connection failed. Is the backend running?", Toast.LENGTH_LONG).show();
            }
        });
    }
}
