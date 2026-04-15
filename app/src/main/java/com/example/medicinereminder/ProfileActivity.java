package com.example.medicinereminder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.medicinereminder.api.ApiClient;
import com.example.medicinereminder.api.ApiService;
import com.example.medicinereminder.models.User;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * ProfileActivity — Mendi redesign.
 * Fetches user info from backend, shows name/email/role, medicine count, logout.
 */
public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvRole;
    private TextView tvTotalMedicines;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);

        tvName           = findViewById(R.id.tv_profile_name);
        tvEmail          = findViewById(R.id.tv_profile_email);
        tvRole           = findViewById(R.id.tv_profile_role);
        tvTotalMedicines = findViewById(R.id.tv_total_medicines_profile);

        Button btnLogout = findViewById(R.id.btn_logout);

        // Show cached user info immediately from SharedPreferences
        String cachedName  = sessionManager.getUserName();
        String cachedEmail = sessionManager.getUserEmail();
        if (cachedName  != null) tvName.setText(cachedName);
        if (cachedEmail != null) tvEmail.setText(cachedEmail);

        // Fetch medicine count for today from MongoDB backend
        fetchTodayMedicineCount();

        // Fetch fresh profile from backend
        fetchProfile();

        btnLogout.setOnClickListener(v -> showLogoutDialog());

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when the activity comes to the foreground
        fetchTodayMedicineCount();
        fetchProfile();
    }

    /** Calls GET /api/medicines?date=TODAY and shows the count. */
    private void fetchTodayMedicineCount() {
        Calendar cal = Calendar.getInstance();
        String today = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH));

        ApiService api = ApiClient.getClient(sessionManager).create(ApiService.class);
        api.getMedicines(today).enqueue(new Callback<List<Medicine>>() {
            @Override
            public void onResponse(Call<List<Medicine>> call, Response<List<Medicine>> response) {
                int left = 0;
                if (response.isSuccessful() && response.body() != null) {
                    left = response.body().size();
                }
                int taken = sessionManager.getTakenCount(today);
                tvTotalMedicines.setText(String.valueOf(left + taken));
            }
            @Override
            public void onFailure(Call<List<Medicine>> call, Throwable t) {
                int taken = sessionManager.getTakenCount(today);
                tvTotalMedicines.setText(String.valueOf(taken));
            }
        });
    }

    private void fetchProfile() {
        ApiService api = ApiClient.getClient(sessionManager).create(ApiService.class);
        api.getProfile().enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    tvName.setText(user.getName());
                    tvEmail.setText(user.getEmail());
                    if (user.getRole() != null) {
                        tvRole.setText("Role: " + user.getRole());
                    }
                } else if (response.code() == 401) {
                    // Token expired
                    sessionManager.logout();
                    startActivity(new Intent(ProfileActivity.this, LoginActivity.class)
                            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    finish();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                // Show cached data — network failure is non-blocking
                Toast.makeText(ProfileActivity.this, "Using cached profile", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (d, w) -> {
                    sessionManager.logout();
                    startActivity(new Intent(this, LoginActivity.class)
                            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_profile);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_main) {
                startActivity(new Intent(this, MainActivity.class)
                        .setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_progress) {
                startActivity(new Intent(this, ProgressActivity.class)
                        .setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                overridePendingTransition(0, 0);
                return true;
            }
            return true;
        });
    }
}
