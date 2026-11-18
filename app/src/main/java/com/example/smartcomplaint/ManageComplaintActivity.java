
package com.example.smartcomplaint;

import android.os.Bundle;
import android.database.Cursor;
import android.app.AlertDialog;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartcomplaint.database.DatabaseHelper;

public class ManageComplaintActivity extends AppCompatActivity {

    TextView tvStatusHistory;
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

        // Initialise views
        tvComplaintDetails = findViewById(R.id.tvComplaintDetails);
        etAssignedTo = findViewById(R.id.etAssignedTo);
        btnAssign = findViewById(R.id.btnAssign);

        spinnerComplaintStatus = findViewById(R.id.spinnerComplaintStatus);
        etStatusRemarks = findViewById(R.id.etStatusRemarks);
        btnUpdateStatus = findViewById(R.id.btnUpdateStatus);
        tvStatusHistory = findViewById(R.id.tvStatusHistory);

        // Status dropdown options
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

        // Validate complaint ID
        if (complaintId == -1) {
            Toast.makeText(this, "Invalid complaint",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load complaint details and history
        loadComplaintDetails();
        loadStatusHistory();

        // Assign Complaint button
        btnAssign.setOnClickListener(v -> {

            String assignedTo = etAssignedTo.getText()
                    .toString().trim();

            if (assignedTo.isEmpty()) {
                etAssignedTo.setError(
                        "Enter staff member or department"
                );
                return;
            }

            boolean updated = databaseHelper.assignComplaint(
                    complaintId,
                    assignedTo
            );

            if (updated) {

                Toast.makeText(this,
                        "Complaint assigned successfully",
                        Toast.LENGTH_SHORT).show();

                finish();

            } else {

                Toast.makeText(this,
                        "Assignment failed",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Update Complaint Status button
        btnUpdateStatus.setOnClickListener(v -> {

            String newStatus = spinnerComplaintStatus
                    .getSelectedItem().toString();

            String remarks = etStatusRemarks.getText()
                    .toString().trim();

            // Every status update requires remarks
            if (remarks.isEmpty()) {
                etStatusRemarks.setError(
                        "Please enter remarks"
                );
                return;
            }

            // Resolution-specific validation
            if (newStatus.equals("Resolved") && remarks.isEmpty()) {
                etStatusRemarks.setError(
                        "Resolution remarks are required to resolve a complaint"
                );
                return;
            }

            // Confirm before resolving
            if (newStatus.equals("Resolved")) {

                new AlertDialog.Builder(this)
                        .setTitle("Resolve Complaint")
                        .setMessage(
                                "Are you sure this complaint has been resolved?"
                        )
                        .setPositiveButton(
                                "Yes, Resolve",
                                (dialog, which) -> {
                                    saveComplaintStatus(newStatus, remarks);
                                }
                        )
                        .setNegativeButton("Cancel", null)
                        .show();

            } else {

                saveComplaintStatus(newStatus, remarks);
            }
        });
    }

    // Save Complaint Status
    private void saveComplaintStatus(String newStatus, String remarks) {

        boolean updated = databaseHelper.updateComplaintStatus(
                complaintId,
                newStatus,
                remarks
        );

        if (updated) {

            Toast.makeText(this,
                    "Complaint status updated successfully",
                    Toast.LENGTH_SHORT).show();

            // Clear remarks
            etStatusRemarks.setText("");

            // Refresh complaint details and history
            loadComplaintDetails();
            loadStatusHistory();

        } else {

            Toast.makeText(this,
                    "Status unchanged or update failed",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Load Status History
    private void loadStatusHistory() {

        Cursor cursor =
                databaseHelper.getStatusHistory(complaintId);

        StringBuilder history = new StringBuilder();

        if (cursor != null) {

            while (cursor.moveToNext()) {

                String oldStatus = cursor.getString(0);
                String newStatus = cursor.getString(1);
                String remarks = cursor.getString(2);
                String updatedAt = cursor.getString(3);

                history.append("Status: ")
                        .append(oldStatus == null ? "Initial" : oldStatus)
                        .append(" → ")
                        .append(newStatus)
                        .append("\nRemarks: ")
                        .append(remarks == null ? "No remarks" : remarks)
                        .append("\nUpdated: ")
                        .append(updatedAt)
                        .append("\n\n----------------------\n\n");
            }

            cursor.close();
        }

        if (history.length() == 0) {

            tvStatusHistory.setText(
                    "No status updates yet."
            );

        } else {

            tvStatusHistory.setText(
                    history.toString()
            );
        }
    }

    // Load Complaint Details
    private void loadComplaintDetails() {

        Cursor cursor =
                databaseHelper.getComplaintById(complaintId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow("title")
                );

                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow("category")
                );

                String description = cursor.getString(
                        cursor.getColumnIndexOrThrow("description")
                );

                String priority = cursor.getString(
                        cursor.getColumnIndexOrThrow("priority")
                );

                String status = cursor.getString(
                        cursor.getColumnIndexOrThrow("status")
                );

                String assignedTo = cursor.getString(
                        cursor.getColumnIndexOrThrow("assigned_to")
                );

                tvComplaintDetails.setText(
                        "Complaint: " + title +
                                "\nCategory: " + category +
                                "\nDescription: " + description +
                                "\nPriority: " + priority +
                                "\nStatus: " + status +
                                "\nAssigned To: " +
                                (assignedTo == null || assignedTo.isEmpty()
                                        ? "Not assigned"
                                        : assignedTo)
                );

                if (assignedTo != null) {
                    etAssignedTo.setText(assignedTo);
                }

                // Select current complaint status in spinner
                int statusPosition = 0;

                for (int i = 0; i < spinnerComplaintStatus.getCount(); i++) {

                    if (spinnerComplaintStatus
                            .getItemAtPosition(i)
                            .toString().equals(status)) {

                        statusPosition = i;
                        break;
                    }
                }

                spinnerComplaintStatus.setSelection(statusPosition);
            }
            cursor.close();
        }
    }
}
