
package com.example.smartcomplaint;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import com.example.smartcomplaint.database.DatabaseHelper;
import androidx.appcompat.app.AppCompatActivity;

public class SubmitComplaintActivity extends AppCompatActivity {

    EditText etTitle, etDescription;
    Spinner spinnerCategory, spinnerPriority;
    Button btnSubmit, btnCancel;
    DatabaseHelper databaseHelper;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_complaint);
        databaseHelper = new DatabaseHelper(this);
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
        btnSubmit.setOnClickListener(v -> {

            String title = etTitle.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();
            String description = etDescription.getText().toString().trim();
            String priority = spinnerPriority.getSelectedItem().toString();

            if (title.isEmpty()) {
                etTitle.setError("Please enter a complaint title");
                etTitle.requestFocus();
                return;
            }
            if (description.isEmpty()) {
                etDescription.setError("Please enter a description");
                etDescription.requestFocus();
                return;
            }
            if (userId == -1) {
                Toast.makeText(this,
                        "Session expired. Please log in again.",
                        Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            long complaintId = databaseHelper.submitComplaint(
                    userId,
                    title,
                    category,
                    description,
                    priority
            );
            if (complaintId != -1) {
                Toast.makeText(this,
                        "Complaint submitted successfully!",
                        Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this,
                        "Failed to submit complaint. Please try again.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
