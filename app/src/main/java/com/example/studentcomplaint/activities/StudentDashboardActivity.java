package com.example.studentcomplaint.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentcomplaint.R;
import com.example.studentcomplaint.database.DatabaseHelper;
import com.example.studentcomplaint.utils.SessionManager;

import java.util.Map;

public class StudentDashboardActivity extends AppCompatActivity {

    private TextView tvStudentName;
    private TextView tvCountTotal, tvCountPending, tvCountInProgress, tvCountResolved;
    private Button btnReportComplaint, btnMyComplaints;
    private ImageButton btnLogout;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        sessionManager = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        // Retrieve userId from Intent if passed from Krithika's LoginActivity, or fallback to SessionManager
        currentUserId = getIntent().getIntExtra("userId", -1);
        if (currentUserId == -1) {
            currentUserId = getIntent().getIntExtra("user_id", -1);
        }
        if (currentUserId == -1) {
            currentUserId = sessionManager.getUserId();
        }

        // Bind Views
        tvStudentName = findViewById(R.id.tvStudentName);
        tvCountTotal = findViewById(R.id.tvCountTotal);
        tvCountPending = findViewById(R.id.tvCountPending);
        tvCountInProgress = findViewById(R.id.tvCountInProgress);
        tvCountResolved = findViewById(R.id.tvCountResolved);

        btnReportComplaint = findViewById(R.id.btnReportComplaint);
        btnMyComplaints = findViewById(R.id.btnMyComplaints);
        btnLogout = findViewById(R.id.btnLogout);

        // Display Student Name from Intent or Session
        String studentName = getIntent().getStringExtra("userName");
        if (studentName == null || studentName.isEmpty()) {
            studentName = getIntent().getStringExtra("name");
        }
        if (studentName == null || studentName.isEmpty()) {
            studentName = sessionManager.getUserName();
        }
        tvStudentName.setText(studentName);

        // Navigation Actions
        btnReportComplaint.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, ReportComplaintActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });

        btnMyComplaints.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, MyComplaintsActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(StudentDashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadComplaintSummary();
    }

    private void loadComplaintSummary() {
        int userId = currentUserId != -1 ? currentUserId : sessionManager.getUserId();
        Map<String, Integer> counts = dbHelper.getStudentComplaintCounts(userId);

        tvCountTotal.setText(String.valueOf(counts.get("total")));
        tvCountPending.setText(String.valueOf(counts.get("pending")));
        tvCountInProgress.setText(String.valueOf(counts.get("in_progress")));
        tvCountResolved.setText(String.valueOf(counts.get("resolved")));
    }
}
