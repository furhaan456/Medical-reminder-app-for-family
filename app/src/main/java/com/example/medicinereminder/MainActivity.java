package com.example.medicinereminder;

import android.app.AlarmManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MedicineAdapter adapter;
    private DatabaseHelper db;
    private TextView emptyView, greetingText;
    private BroadcastReceiver medicineUpdateReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recycler_view);
        emptyView = findViewById(R.id.empty_view);
        greetingText = findViewById(R.id.greeting_text);
        View btnAdd = findViewById(R.id.btn_add_reminder);
        View profileIcon = findViewById(R.id.profile_icon);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize with empty list, update in onResume
        adapter = new MedicineAdapter(this, db.getAllMedicines());
        recyclerView.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddMedicineActivity.class);
            startActivity(intent);
        });

        profileIcon.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        // Request notification permission for Android 13+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(new String[] { android.Manifest.permission.POST_NOTIFICATIONS }, 1);
        }

        // Request exact alarm permission for Android 12+
        checkAndRequestExactAlarmPermission();

        // Register broadcast receiver for medicine updates
        registerMedicineUpdateReceiver();
    }

    private void registerMedicineUpdateReceiver() {
        medicineUpdateReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                // Refresh the medicine list when marked as taken from notification
                loadMedicines();
            }
        };

        IntentFilter filter = new IntentFilter("com.example.medicinereminder.MEDICINE_TAKEN");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(medicineUpdateReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(medicineUpdateReceiver, filter);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (medicineUpdateReceiver != null) {
            unregisterReceiver(medicineUpdateReceiver);
        }
    }

    private void checkAndRequestExactAlarmPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                // Show dialog explaining why we need this permission
                new AlertDialog.Builder(this)
                        .setTitle("Permission Required")
                        .setMessage(
                                "This app needs permission to set exact alarms for medicine reminders. Please enable 'Alarms & reminders' in the next screen.")
                        .setPositiveButton("OK", (dialog, which) -> {
                            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                            startActivity(intent);
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMedicines();
        updateGreeting();
    }

    private void updateGreeting() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserProfile", MODE_PRIVATE);
        String name = prefs.getString("name", "User");
        if (name.isEmpty())
            name = "User";
        greetingText.setText("Hello, " + name + "!");
    }

    private void loadMedicines() {
        List<Medicine> list = db.getAllMedicines();
        List<Medicine> filteredList = new ArrayList<>();
        for (Medicine m : list) {
            if (!m.isTakenToday()) {
                filteredList.add(m);
            }
        }

        if (filteredList.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter.updateList(filteredList);
        }
    }
}
