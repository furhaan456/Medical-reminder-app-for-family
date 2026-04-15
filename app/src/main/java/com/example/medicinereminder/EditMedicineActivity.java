package com.example.medicinereminder;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;

import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.medicinereminder.api.ApiClient;
import com.example.medicinereminder.api.ApiService;
import com.example.medicinereminder.models.MedicineUpdateRequest;
import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * EditMedicineActivity.java — Allows users to edit an existing medicine.
 *
 * Launched from MedicineAdapter on long-press (or an Edit button) with:
 *   Intent.putExtra("medicine_id",   medicine.getId())
 *   Intent.putExtra("medicine_name", medicine.getName())
 *   Intent.putExtra("dosage",        medicine.getDosage())
 *   Intent.putExtra("time",          medicine.getTime())
 *   Intent.putExtra("repeat_daily",  medicine.isRepeatDaily())
 *   Intent.putExtra("image_url",     medicine.getImageUrl())
 *
 * On successful save, sets RESULT_OK so MainActivity refreshes its list.
 */
public class EditMedicineActivity extends AppCompatActivity {

    // ── UI References ─────────────────────────────────────────────────────────
    private EditText etName, etDosage, etTime;
    private CheckBox cbRepeatDaily;
    private Button   btnPickTime, btnSave;
    private ProgressBar progressBar;

    // ── State ─────────────────────────────────────────────────────────────────
    private String medicineId;
    private String imageUrl;          // preserve existing imageUrl
    private int    selectedHour   = 8;
    private int    selectedMinute = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_medicine);

        // ── Toolbar ───────────────────────────────────────────────────────────
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Edit Medicine");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // ── Bind views ────────────────────────────────────────────────────────
        etName       = findViewById(R.id.etEditMedicineName);
        etDosage     = findViewById(R.id.etEditDosage);
        etTime       = findViewById(R.id.etEditTime);
        cbRepeatDaily = findViewById(R.id.cbEditRepeatDaily);
        btnPickTime  = findViewById(R.id.btnEditPickTime);
        btnSave      = findViewById(R.id.btnSaveMedicine);
        progressBar  = findViewById(R.id.progressBarEdit);

        // ── Pre-fill from Intent ───────────────────────────────────────────────
        medicineId = getIntent().getStringExtra("medicine_id");
        imageUrl   = getIntent().getStringExtra("image_url");

        etName.setText(getIntent().getStringExtra("medicine_name"));
        etDosage.setText(getIntent().getStringExtra("dosage"));
        cbRepeatDaily.setChecked(getIntent().getBooleanExtra("repeat_daily", false));

        String existingTime = getIntent().getStringExtra("time");
        if (existingTime != null && existingTime.contains(":")) {
            String[] parts = existingTime.split(":");
            try {
                selectedHour   = Integer.parseInt(parts[0]);
                selectedMinute = Integer.parseInt(parts[1]);
            } catch (NumberFormatException ignored) {}
        }
        updateTimeDisplay();

        // ── Time picker ───────────────────────────────────────────────────────
        btnPickTime.setOnClickListener(v -> {
            new TimePickerDialog(this, (timePicker, h, m) -> {
                selectedHour   = h;
                selectedMinute = m;
                updateTimeDisplay();
            }, selectedHour, selectedMinute, true).show();
        });

        // ── Save button ───────────────────────────────────────────────────────
        btnSave.setOnClickListener(v -> saveMedicine());
    }

    /** Formats and displays the selected time in the read-only time field. */
    private void updateTimeDisplay() {
        String formatted = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute);
        etTime.setText(formatted);
    }

    /** Validates input and calls PUT /api/medicines/{id}. */
    private void saveMedicine() {
        String name    = etName.getText().toString().trim();
        String dosage  = etDosage.getText().toString().trim();
        String time    = etTime.getText().toString().trim();
        boolean repeat = cbRepeatDaily.isChecked();

        if (name.isEmpty()) {
            etName.setError("Medicine name is required");
            etName.requestFocus();
            return;
        }

        if (!time.matches("\\d{2}:\\d{2}")) {
            Snackbar.make(btnSave, "Invalid time format", Snackbar.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        SessionManager sessionManager = new SessionManager(this);
        ApiService apiService = ApiClient.getClient(sessionManager, this)
                .create(ApiService.class);

        MedicineUpdateRequest updateRequest = new MedicineUpdateRequest(
                name, dosage, time, repeat, imageUrl
        );

        apiService.updateMedicine(medicineId, updateRequest)
                .enqueue(new Callback<Medicine>() {
                    @Override
                    public void onResponse(Call<Medicine> call, Response<Medicine> response) {
                        setLoading(false);
                        if (response.isSuccessful() && response.body() != null) {
                            Medicine updated = response.body();
                            Toast.makeText(EditMedicineActivity.this,
                                    "Medicine updated!", Toast.LENGTH_SHORT).show();

                            // ✅ Reschedule alarm
                            ReminderReceiver.cancelAlarm(EditMedicineActivity.this, medicineId);
                            ReminderReceiver.scheduleAlarm(EditMedicineActivity.this, updated);

                            setResult(RESULT_OK);
                            finish();

                        } else {
                            Snackbar.make(btnSave,
                                    "Update failed: " + response.code(),
                                    Snackbar.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Medicine> call, Throwable t) {
                        setLoading(false);
                        Snackbar.make(btnSave,
                                "Network error: " + t.getMessage(),
                                Snackbar.LENGTH_LONG).show();
                    }
                });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
        btnPickTime.setEnabled(!loading);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
