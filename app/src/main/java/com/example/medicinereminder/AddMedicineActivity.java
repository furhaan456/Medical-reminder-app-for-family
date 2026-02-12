package com.example.medicinereminder;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddMedicineActivity extends AppCompatActivity {

    private EditText editName, editDosage;
    private TimePicker timePicker;
    private CheckBox cbDaily;
    private Button btnSave;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medicine);

        db = new DatabaseHelper(this);
        editName = findViewById(R.id.edit_medicine_name);
        editDosage = findViewById(R.id.edit_dosage);
        timePicker = findViewById(R.id.time_picker);
        cbDaily = findViewById(R.id.cb_daily);
        btnSave = findViewById(R.id.btn_save_medicine);

        timePicker.setIs24HourView(true);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveMedicine();
            }
        });
    }

    private void saveMedicine() {
        String name = editName.getText().toString().trim();
        String dosage = editDosage.getText().toString().trim();
        int hour = timePicker.getHour();
        int minute = timePicker.getMinute();
        boolean isDaily = cbDaily.isChecked();

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter medicine name", Toast.LENGTH_SHORT).show();
            return;
        }

        Medicine medicine = new Medicine();
        medicine.setName(name);
        medicine.setDosage(dosage);
        medicine.setHour(hour);
        medicine.setMinute(minute);
        medicine.setEnabled(true);
        medicine.setDaily(isDaily);

        long id = db.addMedicine(medicine);
        medicine.setId((int) id);

        if (id > 0) {
            ReminderReceiver.scheduleAlarm(this, medicine);
            Toast.makeText(this, "Medicine Added", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error adding medicine", Toast.LENGTH_SHORT).show();
        }
    }
}
