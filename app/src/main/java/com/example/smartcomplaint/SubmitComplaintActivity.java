
package com.example.smartcomplaint;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

public class SubmitComplaintActivity extends AppCompatActivity {

    EditText etTitle, etDescription;
    Spinner spinnerCategory, spinnerPriority;
    Button btnSubmit, btnCancel;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_complaint);

        userId = getIntent().getIntExtra("USER_ID", -1);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnCancel = findViewById(R.id.btnCancel);

        String[] categories = {
                "Infrastructure",
                "Hostel",
                "Academics",
                "Canteen",
                "Cleanliness",
                "Other"
        };

        String[] priorities = {
                "Low",
                "Medium",
                "High"
        };

        ArrayAdapter<String> categoryAdapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        ArrayAdapter<String> priorityAdapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item, priorities);
        priorityAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        btnCancel.setOnClickListener(v -> finish());

        // Database submission logic will be added in the next step.
        btnSubmit.setOnClickListener(v -> {
            // Temporary: connect this button to SQLite in Step 3.2.
        });
    }
}
