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
import com.example.medicinereminder.models.SignupRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * SignupActivity.java — Registration screen
 *
 * Flow:
 * 1. User fills in name, email, password, confirm password
 * 2. Client-side validation (passwords match, email format, etc.)
 * 3. Retrofit sends POST /api/auth/signup to backend
 * 4. Backend hashes password, saves user, returns JWT token
 * 5. Token saved → user goes to MainActivity
 */
public class SignupActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etConfirmPassword;
    private Button btnSignup;
    private TextView tvLoginLink;
    private ProgressBar progressBar;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        sessionManager = new SessionManager(this);
        apiService = ApiClient.getClient(sessionManager).create(ApiService.class);

        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnSignup = findViewById(R.id.btn_signup);
        tvLoginLink = findViewById(R.id.tv_login_link);
        progressBar = findViewById(R.id.progress_bar);

        btnSignup.setOnClickListener(v -> attemptSignup());

        tvLoginLink.setOnClickListener(v -> finish()); // Go back to LoginActivity
    }

    private void attemptSignup() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // --- Client-Side Validation ---
        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }
        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        // Show loading
        progressBar.setVisibility(View.VISIBLE);
        btnSignup.setEnabled(false);

        // --- API Call ---
        SignupRequest request = new SignupRequest(name, email, password);
        Call<AuthResponse> call = apiService.signup(request);

        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnSignup.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();

                    // ✅ Save the JWT token immediately after signup
                    sessionManager.saveToken(authResponse.getToken());
                    if (authResponse.getUser() != null) {
                        sessionManager.saveUserInfo(
                                authResponse.getUser().getName(),
                                authResponse.getUser().getEmail());
                    }

                    Toast.makeText(SignupActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();

                    // Go to main app — clear the back stack
                    Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);

                } else if (response.code() == 400) {
                    Toast.makeText(SignupActivity.this,
                            "Email already registered. Please login.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(SignupActivity.this,
                            "Signup failed. Try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSignup.setEnabled(true);
                Toast.makeText(SignupActivity.this,
                        "Connection failed. Is the backend running?", Toast.LENGTH_LONG).show();
            }
        });
    }
}
