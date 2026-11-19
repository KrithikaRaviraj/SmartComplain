
package com.example.smartcomplaint;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartcomplaint.database.DatabaseHelper;

public class ComplaintDetailsActivity extends AppCompatActivity {

    TextView tvTitle, tvCategory, tvDescription;
    TextView tvPriority, tvStatus, tvAssignedTo;
    TextView tvCreatedAt, tvHistory;

    DatabaseHelper databaseHelper;

    int userId;
    int complaintId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_details);

        tvTitle = findViewById(R.id.tvTitle);
        tvCategory = findViewById(R.id.tvCategory);
        tvDescription = findViewById(R.id.tvDescription);
        tvPriority = findViewById(R.id.tvPriority);
        tvStatus = findViewById(R.id.tvStatus);
        tvAssignedTo = findViewById(R.id.tvAssignedTo);
        tvCreatedAt = findViewById(R.id.tvCreatedAt);
        tvHistory = findViewById(R.id.tvHistory);

        databaseHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);
        complaintId = getIntent().getIntExtra("COMPLAINT_ID", -1);

        if (userId == -1 || complaintId == -1) {
            Toast.makeText(this,
                    "Invalid complaint details.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadComplaintDetails();
        loadStatusHistory();
    }

    private void loadComplaintDetails() {

        Cursor cursor = databaseHelper.getStudentComplaintById(
                complaintId, userId);

        try {
            if (cursor != null && cursor.moveToFirst()) {

                tvTitle.setText(cursor.getString(
                        cursor.getColumnIndexOrThrow("title")));

                tvCategory.setText("Category: " + cursor.getString(
                        cursor.getColumnIndexOrThrow("category")));

                tvDescription.setText("Description: " + cursor.getString(
                        cursor.getColumnIndexOrThrow("description")));

                tvPriority.setText("Priority: " + cursor.getString(
                        cursor.getColumnIndexOrThrow("priority")));

                tvStatus.setText("Current Status: " + cursor.getString(
                        cursor.getColumnIndexOrThrow("status")));

                String assignedTo = cursor.getString(
                        cursor.getColumnIndexOrThrow("assigned_to"));

                tvAssignedTo.setText("Assigned To: "
                        + (assignedTo == null ? "Not assigned yet" : assignedTo));

                tvCreatedAt.setText("Submitted: " + cursor.getString(
                        cursor.getColumnIndexOrThrow("created_at")));

            } else {
                Toast.makeText(this,
                        "Complaint not found.",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    private void loadStatusHistory() {

        Cursor cursor = databaseHelper.getStatusHistory(complaintId);
        StringBuilder history = new StringBuilder();

        try {
            if (cursor != null && cursor.moveToFirst()) {

                do {
                    String oldStatus = cursor.getString(
                            cursor.getColumnIndexOrThrow("old_status"));

                    String newStatus = cursor.getString(
                            cursor.getColumnIndexOrThrow("new_status"));

                    String remarks = cursor.getString(
                            cursor.getColumnIndexOrThrow("remarks"));

                    String updatedAt = cursor.getString(
                            cursor.getColumnIndexOrThrow("updated_at"));

                    history.append("Status: ")
                            .append(oldStatus == null
                                    ? "Initial"
                                    : oldStatus)
                            .append(" → ")
                            .append(newStatus)
                            .append("\nRemarks: ")
                            .append(remarks == null ? "None" : remarks)
                            .append("\nUpdated: ")
                            .append(updatedAt)
                            .append("\n\n");

                } while (cursor.moveToNext());
            } else {
                history.append("No status updates available.");
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        tvHistory.setText(history.toString());
    }
}
