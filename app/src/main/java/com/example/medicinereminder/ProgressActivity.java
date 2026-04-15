package com.example.medicinereminder;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.medicinereminder.api.ApiClient;
import com.example.medicinereminder.api.ApiService;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * ProgressActivity — Shows today's medication statistics fetched from the MongoDB backend.
 *
 * Calls GET /api/medicines?date=TODAY to get today's medicines.
 * Total = medicines returned by API (remaining today).
 */
public class ProgressActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private TextView tvTotal, tvProgress, tvSkipped, tvDateRange;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        sessionManager = new SessionManager(this);

        tvDateRange = findViewById(R.id.tv_date_range);
        tvTotal     = findViewById(R.id.tv_total_medicines);
        tvProgress  = findViewById(R.id.tv_progress_count);
        tvSkipped   = findViewById(R.id.tv_skipped_count);

        // Set date label
        SimpleDateFormat sdf = new SimpleDateFormat("d MMM yyyy", Locale.getDefault());
        tvDateRange.setText("Week of " + sdf.format(new Date()));

        // Fetch today's medicines from API
        loadTodayStats();

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTodayStats();
    }

    // ── Load stats from API ───────────────────────────────────────────────────

    private void loadTodayStats() {
        String today = getTodayDate();

        ApiService api = ApiClient.getClient(sessionManager).create(ApiService.class);
        api.getMedicines(today).enqueue(new Callback<List<Medicine>>() {
            @Override
            public void onResponse(Call<List<Medicine>> call, Response<List<Medicine>> response) {
                int left = 0;
                if (response.isSuccessful() && response.body() != null) {
                    left = response.body().size(); // Medicines not yet taken today
                }
                int taken = sessionManager.getTakenCount(today);
                int total = left + taken;

                updateStats(total, taken);
                buildBarChart(); 
            }

            @Override
            public void onFailure(Call<List<Medicine>> call, Throwable t) {
                int taken = sessionManager.getTakenCount(today);
                updateStats(taken, taken); // If network fails, show what we know is taken
                buildBarChart();
            }

        });
    }

    private void updateStats(int total, int taken) {
        tvTotal.setText(String.valueOf(total));
        tvProgress.setText(String.valueOf(taken));
        tvSkipped.setText("0");     // skipped tracked separately in future
    }

    // ── Bar chart ─────────────────────────────────────────────────────────────

    private void buildBarChart() {
        LinearLayout container = findViewById(R.id.bar_chart_container);
        container.removeAllViews();

        int maxHeight = 120; // in dp roughly

        // Current day of week (1=Sun ... 7=Sat)
        Calendar cal = Calendar.getInstance();
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        int todayIndex = (dow == Calendar.SUNDAY) ? 6 : (dow - Calendar.MONDAY);

        // We want to show Mon, Tue, Wed, Thu, Fri, Sat, Sun
        // We'll calculate the date for each of these placeholders
        Calendar startMon = (Calendar) cal.clone();
        int offset = (dow == Calendar.SUNDAY) ? -6 : (Calendar.MONDAY - dow);
        startMon.add(Calendar.DAY_OF_YEAR, offset);

        for (int i = 0; i < 7; i++) {
            Calendar current = (Calendar) startMon.clone();
            current.add(Calendar.DAY_OF_YEAR, i);
            String dateLabel = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                    current.get(Calendar.YEAR),
                    current.get(Calendar.MONTH) + 1,
                    current.get(Calendar.DAY_OF_MONTH));

            int total = sessionManager.getTotalCount(dateLabel);
            int taken = sessionManager.getTakenCount(dateLabel);

            // Calculate percentage for height (0.0 to 1.0)
            float pct = (total > 0) ? (float) taken / total : 0f;
            if (pct < 0.1f && total > 0) pct = 0.1f; // Show a tiny bit if there are medicines but none taken

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, (int) (maxHeight * pct * 3)); // *3 for visual scale
            params.weight = 1;
            params.setMargins(8, 0, 8, 2);

            android.view.View bar = new android.view.View(this);
            bar.setLayoutParams(params);
            
            GradientDrawable gd = new GradientDrawable();
            // Match the photo: light blue for others, bright blue for today
            int colorRes = (i == todayIndex) ? R.color.primary : R.color.primary_light;
            gd.setColor(getResources().getColor(colorRes, getTheme()));
            gd.setCornerRadii(new float[]{12, 12, 12, 12, 0, 0, 0, 0});
            bar.setBackground(gd);

            container.addView(bar);
        }
    }


    // ── Bottom navigation ─────────────────────────────────────────────────────

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_progress);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_main) {
                startActivity(new Intent(this, MainActivity.class)
                        .setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class)
                        .setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                overridePendingTransition(0, 0);
                return true;
            }
            return true;
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String getTodayDate() {
        Calendar cal = Calendar.getInstance();
        return String.format(Locale.getDefault(), "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH));
    }
}
