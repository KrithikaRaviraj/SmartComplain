package com.example.studentcomplaint.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentcomplaint.R;
import com.example.studentcomplaint.adapters.ComplaintAdapter;
import com.example.studentcomplaint.database.DatabaseHelper;
import com.example.studentcomplaint.models.Complaint;
import com.example.studentcomplaint.utils.SessionManager;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MyComplaintsActivity extends AppCompatActivity {

    private RecyclerView rvComplaints;
    private LinearLayout llEmptyState;
    private ExtendedFloatingActionButton fabAddComplaint;
    private ChipGroup chipGroupFilter;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ComplaintAdapter adapter;
    private List<Complaint> allComplaints = new ArrayList<>();
    private List<Complaint> displayedComplaints = new ArrayList<>();

    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_complaints);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        // Retrieve userId from Intent or SessionManager
        currentUserId = getIntent().getIntExtra("userId", -1);
        if (currentUserId == -1) {
            currentUserId = getIntent().getIntExtra("user_id", -1);
        }
        if (currentUserId == -1) {
            currentUserId = sessionManager.getUserId();
        }

        rvComplaints = findViewById(R.id.rvComplaints);
        llEmptyState = findViewById(R.id.llEmptyState);
        fabAddComplaint = findViewById(R.id.fabAddComplaint);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);

        rvComplaints.setLayoutManager(new LinearLayoutManager(this));

        setupFilterChips();

        fabAddComplaint.setOnClickListener(v -> {
            Intent intent = new Intent(MyComplaintsActivity.this, ReportComplaintActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
    }

    private void setupFilterChips() {
        chipGroupFilter.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipPending) {
                filterByStatus("Pending");
            } else if (checkedId == R.id.chipInProgress) {
                filterByStatus("In Progress");
            } else if (checkedId == R.id.chipResolved) {
                filterByStatus("Resolved");
            } else {
                // "All" or unselected
                filterByStatus("All");
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudentComplaints();
    }

    private void loadStudentComplaints() {
        int studentId = currentUserId != -1 ? currentUserId : sessionManager.getUserId();
        if (studentId == -1) {
            studentId = 1; // Default demo student fallback
        }

        allComplaints = dbHelper.getComplaintsByUserId(studentId);
        filterByStatus(getSelectedFilterStatus());
    }

    private String getSelectedFilterStatus() {
        int checkedId = chipGroupFilter.getCheckedChipId();
        if (checkedId == R.id.chipPending) return "Pending";
        if (checkedId == R.id.chipInProgress) return "In Progress";
        if (checkedId == R.id.chipResolved) return "Resolved";
        return "All";
    }

    private void filterByStatus(String status) {
        displayedComplaints.clear();

        if ("All".equalsIgnoreCase(status)) {
            displayedComplaints.addAll(allComplaints);
        } else if ("Pending".equalsIgnoreCase(status)) {
            for (Complaint c : allComplaints) {
                if ("Reported".equalsIgnoreCase(c.getStatus()) || "Acknowledged".equalsIgnoreCase(c.getStatus())) {
                    displayedComplaints.add(c);
                }
            }
        } else if ("In Progress".equalsIgnoreCase(status)) {
            for (Complaint c : allComplaints) {
                if ("Assigned".equalsIgnoreCase(c.getStatus()) || "In Progress".equalsIgnoreCase(c.getStatus())) {
                    displayedComplaints.add(c);
                }
            }
        } else if ("Resolved".equalsIgnoreCase(status)) {
            for (Complaint c : allComplaints) {
                if ("Resolved".equalsIgnoreCase(c.getStatus())) {
                    displayedComplaints.add(c);
                }
            }
        }

        if (displayedComplaints.isEmpty()) {
            llEmptyState.setVisibility(View.VISIBLE);
            rvComplaints.setVisibility(View.GONE);
        } else {
            llEmptyState.setVisibility(View.GONE);
            rvComplaints.setVisibility(View.VISIBLE);

            adapter = new ComplaintAdapter(this, displayedComplaints, complaint -> {
                Intent intent = new Intent(MyComplaintsActivity.this, ComplaintDetailsActivity.class);
                intent.putExtra("complaint_id", complaint.getComplaintId());
                startActivity(intent);
            });
            rvComplaints.setAdapter(adapter);
        }
    }
}
