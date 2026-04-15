package com.example.medicinereminder;

import android.app.AlarmManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.medicinereminder.api.ApiClient;
import com.example.medicinereminder.api.ApiService;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * MainActivity — fetches medicines from MongoDB backend for the selected date.
 *
 * Date-strip → tap a date → GET /api/medicines?date=YYYY-MM-DD
 * Response medicines are grouped into Morning / Noon / Night sections.
 * Long-press on a medicine card → DELETE /api/medicines/{id}
 */
public class MainActivity extends AppCompatActivity {

    private RecyclerView rvMorning, rvNoon, rvEvening;
    private MedicineAdapter adapterMorning, adapterNoon, adapterEvening;
    private View sectionMorning, sectionNoon, sectionEvening;
    private View emptyState;
    private TextView greetingText, tvMonth, btnThemeToggle;
    private TextView tvStatTotal, tvStatTaken, tvStatRemaining;

    private SessionManager sessionManager;
    private BroadcastReceiver medicineUpdateReceiver;

    private static final String PREF_THEME = "AppTheme";
    private static final String KEY_DARK_MODE = "is_dark_mode";
    private static final String PREF_NOTES = "FeelNotes";
    private static final String KEY_NOTE = "feel_note";

    // Currently selected date as "YYYY-MM-DD"
    private String selectedDate;
    private int todayDayOfMonth;
    // The 7 date numbers shown in the strip (for click → string conversion)
    private List<Integer> stripDates = new ArrayList<>();
    private Calendar stripStartMonday;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applyThemeFromPrefs();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class)
                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            finish();
            return;
        }

        // Cache today
        Calendar todayCal = Calendar.getInstance();
        todayDayOfMonth = todayCal.get(Calendar.DAY_OF_MONTH);
        selectedDate = formatDate(todayCal);

        // Bind views
        greetingText   = findViewById(R.id.greeting_text);
        tvMonth        = findViewById(R.id.tv_month);
        btnThemeToggle = findViewById(R.id.btn_theme_toggle);
        emptyState     = findViewById(R.id.empty_state);

        tvStatTotal     = findViewById(R.id.tv_stat_total);
        tvStatTaken     = findViewById(R.id.tv_stat_taken);
        tvStatRemaining = findViewById(R.id.tv_stat_remaining);

        sectionMorning = findViewById(R.id.section_morning);
        sectionNoon    = findViewById(R.id.section_noon);
        sectionEvening = findViewById(R.id.section_evening);

        rvMorning = findViewById(R.id.rv_morning);
        rvNoon    = findViewById(R.id.rv_noon);
        rvEvening = findViewById(R.id.rv_evening);

        rvMorning.setLayoutManager(new LinearLayoutManager(this));
        rvNoon.setLayoutManager(new LinearLayoutManager(this));
        rvEvening.setLayoutManager(new LinearLayoutManager(this));

        adapterMorning = new MedicineAdapter(this, new ArrayList<>(), sessionManager);
        adapterNoon    = new MedicineAdapter(this, new ArrayList<>(), sessionManager);
        adapterEvening = new MedicineAdapter(this, new ArrayList<>(), sessionManager);


        // Notify adapters to refresh list after delete
        MedicineAdapter.OnDataChangedListener refreshListener = () -> loadMedicines();
        adapterMorning.setOnDataChangedListener(refreshListener);
        adapterNoon.setOnDataChangedListener(refreshListener);
        adapterEvening.setOnDataChangedListener(refreshListener);

        rvMorning.setAdapter(adapterMorning);
        rvNoon.setAdapter(adapterNoon);
        rvEvening.setAdapter(adapterEvening);

        // Theme toggle
        updateThemeIcon();
        btnThemeToggle.setOnClickListener(v -> { toggleTheme(); updateThemeIcon(); });

        // Add medicine button
        View btnAdd = findViewById(R.id.btn_add_reminder);
        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddMedicineActivity.class);
            intent.putExtra("selected_date", selectedDate);
            startActivity(intent);
        });

        // Month label
        String month = new SimpleDateFormat("MMMM", Locale.getDefault()).format(new Date());
        tvMonth.setText(month + "  \uD83D\uDCC5");

        // Feel today notepad
        View feelCard = findViewById(R.id.card_feel);
        if (feelCard != null) feelCard.setOnClickListener(v -> openFeelNotepad());

        setupDateStrip();
        setupBottomNavigation();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);

        checkExactAlarmPermission();
        registerMedicineUpdateReceiver();
    }

    // ── Load medicines from API ────────────────────────────────────────────────

    private void loadMedicines() {
        ApiService api = ApiClient.getClient(sessionManager, this).create(ApiService.class);
        api.getMedicines(selectedDate).enqueue(new Callback<List<Medicine>>() {
            @Override
            public void onResponse(Call<List<Medicine>> call, Response<List<Medicine>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    groupAndDisplay(response.body());
                } else {
                    Toast.makeText(MainActivity.this,
                            "Could not load medicines", Toast.LENGTH_SHORT).show();
                    groupAndDisplay(new ArrayList<>());
                }
            }

            @Override
            public void onFailure(Call<List<Medicine>> call, Throwable t) {
                Toast.makeText(MainActivity.this,
                        "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                groupAndDisplay(new ArrayList<>());
            }
        });
    }

    /**
     * Groups medicines into Morning / Noon / Night buckets:
     *   Morning → 05:00–11:59
     *   Noon    → 12:00–16:59
     *   Night   → 17:00–23:59  (and 00:00–04:59)
     */
    private void groupAndDisplay(List<Medicine> medicines) {
        List<Medicine> morning = new ArrayList<>();
        List<Medicine> noon    = new ArrayList<>();
        List<Medicine> evening = new ArrayList<>();

        for (Medicine m : medicines) {
            int hour = m.getHour(); // parses "HH:MM" string
            if (hour >= 5 && hour < 12) {
                morning.add(m);
            } else if (hour >= 12 && hour < 17) {
                noon.add(m);
            } else {
                evening.add(m);
            }
        }

        // Update Stats
        // Update Stats from SessionManager
        int left  = medicines.size();
        int taken = sessionManager.getTakenCount(selectedDate);
        int total = left + taken;

        tvStatTotal.setText(String.valueOf(total));
        tvStatTaken.setText(String.valueOf(taken));
        tvStatRemaining.setText(String.valueOf(left));

        boolean hasAny = !morning.isEmpty() || !noon.isEmpty() || !evening.isEmpty();
        emptyState.setVisibility(hasAny ? View.GONE : View.VISIBLE);

        setSection(sectionMorning, adapterMorning, morning);
        setSection(sectionNoon,    adapterNoon,    noon);
        setSection(sectionEvening, adapterEvening, evening);
    }


    private void setSection(View section, MedicineAdapter adapter, List<Medicine> list) {
        if (list.isEmpty()) {
            section.setVisibility(View.GONE);
        } else {
            section.setVisibility(View.VISIBLE);
            adapter.updateList(list);
        }
    }

    // ── Date strip ────────────────────────────────────────────────────────────

    private void setupDateStrip() {
        RecyclerView rvDateStrip = findViewById(R.id.rv_date_strip);
        rvDateStrip.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        Calendar cal = Calendar.getInstance();
        int today = cal.get(Calendar.DAY_OF_MONTH);
        int todayIndex = 0;

        List<String>  dayLetters  = Arrays.asList("M", "T", "W", "T", "F", "S", "S");
        stripDates = new ArrayList<>();

        // Start from Monday of this week
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        stripStartMonday = (Calendar) cal.clone();

        for (int i = 0; i < 7; i++) {
            int d = cal.get(Calendar.DAY_OF_MONTH);
            stripDates.add(d);
            if (d == today) todayIndex = i;
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        List<Integer> finalDates = stripDates;
        DateAdapter adapter = new DateAdapter(this, dayLetters, stripDates, todayIndex, pos -> {
            // Build date string for tapped position
            Calendar selected = (Calendar) stripStartMonday.clone();
            selected.add(Calendar.DAY_OF_MONTH, pos);
            selectedDate = formatDate(selected);
            loadMedicines();
        });
        rvDateStrip.setAdapter(adapter);
    }

    // ── Bottom navigation ─────────────────────────────────────────────────────

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_main);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_progress) {
                startActivity(new Intent(this, ProgressActivity.class)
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

    // ── Feel notepad ──────────────────────────────────────────────────────────

    private void openFeelNotepad() {
        SharedPreferences prefs = getSharedPreferences(PREF_NOTES, MODE_PRIVATE);
        String savedNote = prefs.getString(KEY_NOTE, "");

        EditText editText = new EditText(this);
        editText.setHint("Write how you feel today…");
        editText.setText(savedNote);
        editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        editText.setMinLines(4);
        editText.setMaxLines(8);
        editText.setGravity(Gravity.TOP | Gravity.START);

        FrameLayout container = new FrameLayout(this);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(48, 8, 48, 8);
        editText.setLayoutParams(lp);
        container.addView(editText);

        new AlertDialog.Builder(this)
                .setTitle("📝  How do you feel today?")
                .setView(container)
                .setPositiveButton("Save", (d, w) ->
                        prefs.edit().putString(KEY_NOTE, editText.getText().toString().trim()).apply())
                .setNegativeButton("Cancel", null)
                .setNeutralButton("Clear", (d, w) -> prefs.edit().remove(KEY_NOTE).apply())
                .show();
    }

    // ── Theme ─────────────────────────────────────────────────────────────────

    private void applyThemeFromPrefs() {
        boolean isDark = getSharedPreferences(PREF_THEME, MODE_PRIVATE)
                .getBoolean(KEY_DARK_MODE, false);
        AppCompatDelegate.setDefaultNightMode(
                isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    private void toggleTheme() {
        boolean newDark = !getSharedPreferences(PREF_THEME, MODE_PRIVATE)
                .getBoolean(KEY_DARK_MODE, false);
        getSharedPreferences(PREF_THEME, MODE_PRIVATE).edit()
                .putBoolean(KEY_DARK_MODE, newDark).apply();
        AppCompatDelegate.setDefaultNightMode(
                newDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    private void updateThemeIcon() {
        boolean isDark = getSharedPreferences(PREF_THEME, MODE_PRIVATE)
                .getBoolean(KEY_DARK_MODE, false);
        btnThemeToggle.setText(isDark ? "\u2600\uFE0F" : "\uD83C\uDF19");
    }

    // ── Broadcast receiver (refreshes list after add) ─────────────────────────

    private void registerMedicineUpdateReceiver() {
        medicineUpdateReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                loadMedicines();
            }
        };
        IntentFilter filter = new IntentFilter("com.example.medicinereminder.MEDICINE_UPDATED");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            registerReceiver(medicineUpdateReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        else
            registerReceiver(medicineUpdateReceiver, filter);
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (medicineUpdateReceiver != null) unregisterReceiver(medicineUpdateReceiver);
    }

    @Override protected void onResume() {
        super.onResume();
        greetingText.setText("Hello, " + sessionManager.getUserName() + "!");
        loadMedicines();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String formatDate(Calendar cal) {
        return String.format(Locale.getDefault(), "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH));
    }

    private void checkExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (am != null && !am.canScheduleExactAlarms()) {
                new AlertDialog.Builder(this)
                        .setTitle("Permission Required")
                        .setMessage("Allow exact alarms for medicine reminders?")
                        .setPositiveButton("OK", (d, w) ->
                                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)))
                        .setNegativeButton("Cancel", null).show();
            }
        }
    }
}
