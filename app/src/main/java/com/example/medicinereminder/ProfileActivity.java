package com.example.medicinereminder;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName, etAge, etLocation, etHealthConditions;
    private Button btnSave;
    private ImageView btnBack;

    private static final String PREFS_NAME = "UserProfile";
    private static final String KEY_NAME = "name";
    private static final String KEY_AGE = "age";
    private static final String KEY_LOCATION = "location";
    private static final String KEY_HEALTH = "health";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        etName = findViewById(R.id.et_name);
        etAge = findViewById(R.id.et_age);
        etLocation = findViewById(R.id.et_location);
        etHealthConditions = findViewById(R.id.et_health_conditions);
        btnSave = findViewById(R.id.btn_save_profile);
        btnBack = findViewById(R.id.btn_back);

        loadProfileData();

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfileData();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadProfileData() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        etName.setText(prefs.getString(KEY_NAME, ""));
        etAge.setText(prefs.getString(KEY_AGE, ""));
        etLocation.setText(prefs.getString(KEY_LOCATION, ""));
        etHealthConditions.setText(prefs.getString(KEY_HEALTH, ""));
    }

    private void saveProfileData() {
        String name = etName.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String health = etHealthConditions.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_AGE, age);
        editor.putString(KEY_LOCATION, location);
        editor.putString(KEY_HEALTH, health);
        editor.apply();

        Toast.makeText(this, "Profile Saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}
