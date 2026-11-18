
package com.example.smartcomplaint;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smartcomplaint.database.DatabaseHelper;

public class ManageComplaintActivity extends AppCompatActivity {
    Spinner spinnerComplaintStatus;
    EditText etStatusRemarks;
    Button btnUpdateStatus;
    DatabaseHelper databaseHelper;
    int complaintId;

    TextView tvComplaintDetails;
    EditText etAssignedTo;
    Button btnAssign;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_complaint);

        databaseHelper = new DatabaseHelper(this);

        complaintId = getIntent().getIntExtra("COMPLAINT_ID", -1);

        tvComplaintDetails = findViewById(R.id.tvComplaintDetails);
        etAssignedTo = findViewById(R.id.etAssignedTo);
        btnAssign = findViewById(R.id.btnAssign);
        spinnerComplaintStatus = findViewById(R.id.spinnerComplaintStatus);
        etStatusRemarks = findViewById(R.id.etStatusRemarks);
        btnUpdateStatus = findViewById(R.id.btnUpdateStatus);

        String[] statusOptions = {
                "Reported",
                "Acknowledged",
                "Assigned",
                "In Progress",
                "Resolved"
        };

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statusOptions
        );

        statusAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerComplaintStatus.setAdapter(statusAdapter);

        if (complaintId == -1) {
            Toast.makeText(this, "Invalid complaint",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadComplaintDetails();

        btnAssign.setOnClickListener(v -> {
            String assignedTo = etAssignedTo.getText().toString().trim();

            if (assignedTo.isEmpty()) {
                etAssignedTo.setError("Enter staff member or department");
                return;
            }

            boolean updated = databaseHelper.assignComplaint(
                    complaintId, assignedTo);

            if (updated) {
                Toast.makeText(this, "Complaint assigned successfully",
                        Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Assignment failed",
                        Toast.LENGTH_SHORT).show();
            }
        });
        btnUpdateStatus.setOnClickListener(v -> {
            String newStatus = spinnerComplaintStatus.getSelectedItem().toString();
            String remarks = etStatusRemarks.getText().toString().trim();
            if (remarks.isEmpty()) {
                etStatusRemarks.setError("Please enter remarks");
                return;
            }
            boolean updated = databaseHelper.updateComplaintStatus(complaintId, newStatus, remarks);
            if (updated) {
                Toast.makeText(this, "Complaint status updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Status unchanged or update failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadComplaintDetails() {
        android.database.Cursor cursor =
                databaseHelper.getComplaintById(complaintId);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow("title"));

                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow("category"));

                String description = cursor.getString(
                        cursor.getColumnIndexOrThrow("description"));

                String priority = cursor.getString(
                        cursor.getColumnIndexOrThrow("priority"));

                String status = cursor.getString(
                        cursor.getColumnIndexOrThrow("status"));

                String assignedTo = cursor.getString(
                        cursor.getColumnIndexOrThrow("assigned_to"));

                tvComplaintDetails.setText(
                        "Complaint: " + title +
                                "\nCategory: " + category +
                                "\nDescription: " + description +
                                "\nPriority: " + priority +
                                "\nStatus: " + status +
                                "\nAssigned To: " +
                                (assignedTo == null ? "Not assigned" : assignedTo)
                );

                if (assignedTo != null) {
                    etAssignedTo.setText(assignedTo);
                }
            }

            cursor.close();
        }
    }
}
