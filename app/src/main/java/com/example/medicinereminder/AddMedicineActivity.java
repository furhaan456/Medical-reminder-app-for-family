package com.example.medicinereminder;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.medicinereminder.api.ApiClient;
import com.example.medicinereminder.api.ApiService;
import com.example.medicinereminder.models.MedicineRequest;
import com.example.medicinereminder.models.UploadResponse;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * AddMedicineActivity — Sends a new medicine to the MongoDB backend.
 */
public class AddMedicineActivity extends AppCompatActivity {

    private EditText editName, editDosage;
    private Button   btnPickDate, btnPickImage;
    private ImageView ivPreview;
    private TimePicker timePicker;
    private CheckBox cbDaily;
    private Button   btnSave;

    private SessionManager sessionManager;
    private String selectedDate;
    private String uploadedImageUrl = ""; // To be filled after successful upload

    // Image Picker Result Launcher
    private final ActivityResultLauncher<String> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    ivPreview.setImageURI(uri);
                    ivPreview.setVisibility(View.VISIBLE);
                    uploadImage(uri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medicine);

        sessionManager = new SessionManager(this);

        editName    = findViewById(R.id.edit_medicine_name);
        editDosage  = findViewById(R.id.edit_dosage);
        btnPickDate = findViewById(R.id.btn_pick_date);
        btnPickImage = findViewById(R.id.btn_pick_image);
        ivPreview    = findViewById(R.id.iv_medicine_preview);
        timePicker  = findViewById(R.id.time_picker);
        cbDaily     = findViewById(R.id.cb_daily);
        btnSave     = findViewById(R.id.btn_save_medicine);

        timePicker.setIs24HourView(true);

        selectedDate = getIntent().getStringExtra("selected_date");
        if (selectedDate == null || selectedDate.isEmpty()) {
            selectedDate = getTodayDate();
        }
        btnPickDate.setText("📅 " + selectedDate);
        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnPickImage.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        btnSave.setOnClickListener(v -> saveMedicine());
    }

    // ── Upload Image ──────────────────────────────────────────────────────────

    private void uploadImage(android.net.Uri uri) {
        try {
            // 1. Copy stream to a temp file
            File tempFile = new File(getCacheDir(), "upload_temp_" + System.currentTimeMillis() + ".jpg");
            try (InputStream is = getContentResolver().openInputStream(uri);
                 FileOutputStream fos = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[4096];
                int read;
                while ((read = is.read(buffer)) != -1) fos.write(buffer, 0, read);
            }

            // 2. Wrap in RequestBody
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), tempFile);
            MultipartBody.Part body = MultipartBody.Part.createFormData("file", tempFile.getName(), requestFile);

            // 3. Call API
            btnSave.setEnabled(false);
            btnSave.setText("UPLOADING IMAGE...");

            ApiService api = ApiClient.getClient(sessionManager, this).create(ApiService.class);
            api.uploadFile(body).enqueue(new Callback<UploadResponse>() {
                @Override
                public void onResponse(Call<UploadResponse> call, Response<UploadResponse> response) {
                    btnSave.setEnabled(true);
                    btnSave.setText("SAVE MEDICINE");
                    if (response.isSuccessful() && response.body() != null) {
                        uploadedImageUrl = response.body().getUrl();
                        Toast.makeText(AddMedicineActivity.this, "Image uploaded!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(AddMedicineActivity.this, "Upload failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<UploadResponse> call, Throwable t) {
                    btnSave.setEnabled(true);
                    btnSave.setText("SAVE MEDICINE");
                    Toast.makeText(AddMedicineActivity.this, "Network error during upload", Toast.LENGTH_SHORT).show();
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Failed to prepare image", Toast.LENGTH_SHORT).show();
        }
    }


    // ── Date picker ───────────────────────────────────────────────────────────

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        int y = cal.get(Calendar.YEAR);
        int m = cal.get(Calendar.MONTH);
        int d = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    // month is 0-indexed in Calendar — add 1 for display
                    selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                            year, month + 1, day);
                    btnPickDate.setText("📅 " + selectedDate);
                }, y, m, d);

        // Don't allow picking a past date (optional — comment out to allow)
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    // ── Save ──────────────────────────────────────────────────────────────────

    private void saveMedicine() {
        String name   = editName.getText().toString().trim();
        String dosage = editDosage.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter medicine name", Toast.LENGTH_SHORT).show();
            return;
        }

        int hour   = timePicker.getHour();
        int minute = timePicker.getMinute();
        String time = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
        boolean isRepeatDaily = cbDaily.isChecked();

        // Build request body (includes uploaded image link if any)
        MedicineRequest request = new MedicineRequest(name, dosage, selectedDate, time, isRepeatDaily, uploadedImageUrl);


        // Disable button to prevent double-tapping
        btnSave.setEnabled(false);

        // Call backend API
        ApiService api = ApiClient.getClient(sessionManager, this).create(ApiService.class);
        api.addMedicine(request).enqueue(new Callback<Medicine>() {
            @Override
            public void onResponse(Call<Medicine> call, Response<Medicine> response) {
                btnSave.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    Medicine saved = response.body();
                    Toast.makeText(AddMedicineActivity.this,
                            "Medicine added for " + selectedDate, Toast.LENGTH_SHORT).show();

                    // ✅ 1. Schedule the alarm
                    ReminderReceiver.scheduleAlarm(AddMedicineActivity.this, saved);

                    // ✅ 2. Increment "Total" for this date in SharedPreferences for the graph
                    sessionManager.incrementTotalCount(selectedDate);

                    // Tell MainActivity to refresh its list
                    sendBroadcast(new Intent("com.example.medicinereminder.MEDICINE_UPDATED"));
                    finish();

                } else {
                    Toast.makeText(AddMedicineActivity.this,
                            "Failed to add medicine (code: " + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Medicine> call, Throwable t) {
                btnSave.setEnabled(true);
                Toast.makeText(AddMedicineActivity.this,
                        "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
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
