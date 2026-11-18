
package com.example.smartcomplaint;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartcomplaint.database.DatabaseHelper;

public class AdminDashboardActivity extends AppCompatActivity {
    TextView tvAcknowledged, tvAssigned;
    TextView tvTotal, tvReported, tvInProgress, tvResolved;
    Button btnViewComplaints, btnSearchComplaints, btnLogout;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        databaseHelper = new DatabaseHelper(this);

        tvTotal = findViewById(R.id.tvTotal);
        tvReported = findViewById(R.id.tvReported);
        tvInProgress = findViewById(R.id.tvInProgress);
        tvResolved = findViewById(R.id.tvResolved);

        btnViewComplaints = findViewById(R.id.btnViewComplaints);
        btnSearchComplaints = findViewById(R.id.btnSearchComplaints);
        btnLogout = findViewById(R.id.btnLogout);
        tvAcknowledged = findViewById(R.id.tvAcknowledged);
        tvAssigned = findViewById(R.id.tvAssigned);
        loadDashboardCounts();
        btnViewComplaints.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(AdminDashboardActivity.this, AdminComplaintsActivity.class);
            startActivity(intent);
        });
        btnSearchComplaints.setOnClickListener(v -> {
            Toast.makeText(this, "Search and filters will be implemented later", Toast.LENGTH_SHORT).show();
        });
        btnLogout.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null) {
            loadDashboardCounts();
        }
    }

    private void loadDashboardCounts() {

        tvTotal.setText(String.valueOf(databaseHelper.getTotalComplaints()));
        tvReported.setText(String.valueOf(databaseHelper.getComplaintCountByStatus("Reported")));
        tvInProgress.setText(String.valueOf(databaseHelper.getComplaintCountByStatus("In Progress")));
        tvResolved.setText(String.valueOf(databaseHelper.getComplaintCountByStatus("Resolved")));
        tvAcknowledged.setText(
                "Acknowledged: " +
                        databaseHelper.getComplaintCountByStatus("Acknowledged")
        );

        tvAssigned.setText(
                "Assigned: " +
                        databaseHelper.getComplaintCountByStatus("Assigned")
        );
    }
}
