
package com.example.smartcomplaint;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class StudentDashboardActivity extends AppCompatActivity {

    TextView tvWelcome;
    Button btnSubmitComplaint, btnMyComplaints, btnLogout;

    int userId;
    String studentName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        tvWelcome = findViewById(R.id.tvWelcome);
        btnSubmitComplaint = findViewById(R.id.btnSubmitComplaint);
        btnMyComplaints = findViewById(R.id.btnMyComplaints);
        btnLogout = findViewById(R.id.btnLogout);

        userId = getIntent().getIntExtra("USER_ID", -1);
        studentName = getIntent().getStringExtra("USER_NAME");

        if (userId == -1) {
            Toast.makeText(this,
                    "Please log in again.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (studentName == null || studentName.trim().isEmpty()) {
            studentName = "Student";
        }
        tvWelcome.setText("Welcome, " + studentName + "!");
        btnSubmitComplaint.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, SubmitComplaintActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });
        btnMyComplaints.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, MyComplaintsActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });
        btnLogout.setOnClickListener(v -> finish());
    }
}
