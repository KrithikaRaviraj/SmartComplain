package com.example.smartcomplaint;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartcomplaint.database.DatabaseHelper;
import java.util.ArrayList;

public class MyComplaintsActivity extends AppCompatActivity {
    Spinner spinnerStatusFilter;
    ListView listViewComplaints;
    TextView tvEmpty;
    DatabaseHelper databaseHelper;

    int userId;
    ArrayList<Integer> complaintIds = new ArrayList<>();
    ArrayList<String> allComplaints = new ArrayList<>();
    ArrayList<Integer> allComplaintIds = new ArrayList<>();
    ArrayAdapter<String> complaintAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_complaints);

        listViewComplaints = findViewById(R.id.listViewComplaints);
        tvEmpty = findViewById(R.id.tvEmpty);
        spinnerStatusFilter = findViewById(R.id.spinnerStatusFilter);
        spinnerStatusFilter.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id) {
                        filterComplaints(
                                spinnerStatusFilter.getSelectedItem().toString());
                    }
                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                });
        String[] statuses = {
                "All Complaints",
                "Reported",
                "Assigned",
                "In Progress",
                "Resolved",
                "Rejected"
        };
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatusFilter.setAdapter(statusAdapter);
        databaseHelper = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);

        if (userId == -1) {
            finish();
            return;
        }
        loadComplaints();
    }


    private void loadComplaints() {

        allComplaints.clear();
        allComplaintIds.clear();

        Cursor cursor = databaseHelper.getStudentComplaints(userId);

        try {
            if (cursor != null && cursor.moveToFirst()) {

                do {
                    int complaintId = cursor.getInt(
                            cursor.getColumnIndexOrThrow("complaint_id"));

                    String title = cursor.getString(
                            cursor.getColumnIndexOrThrow("title"));

                    String category = cursor.getString(
                            cursor.getColumnIndexOrThrow("category"));

                    String priority = cursor.getString(
                            cursor.getColumnIndexOrThrow("priority"));

                    String status = cursor.getString(
                            cursor.getColumnIndexOrThrow("status"));

                    String date = cursor.getString(
                            cursor.getColumnIndexOrThrow("created_at"));

                    String item = "Title: " + title
                            + "\nCategory: " + category
                            + "\nPriority: " + priority
                            + "\nStatus: " + status
                            + "\nSubmitted: " + date;

                    allComplaintIds.add(complaintId);
                    allComplaints.add(item);

                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        filterComplaints(spinnerStatusFilter.getSelectedItem().toString());
    }

    private void filterComplaints(String selectedStatus) {

        ArrayList<String> filteredComplaints = new ArrayList<>();
        ArrayList<Integer> filteredIds = new ArrayList<>();

        Cursor cursor = databaseHelper.getStudentComplaints(userId);

        try {
            if (cursor != null && cursor.moveToFirst()) {

                do {
                    int complaintId = cursor.getInt(
                            cursor.getColumnIndexOrThrow("complaint_id"));

                    String status = cursor.getString(
                            cursor.getColumnIndexOrThrow("status"));

                    if (selectedStatus.equals("All Complaints")
                            || selectedStatus.equals(status)) {

                        int index = allComplaintIds.indexOf(complaintId);

                        if (index != -1) {
                            filteredIds.add(complaintId);
                            filteredComplaints.add(allComplaints.get(index));
                        }
                    }

                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        if (filteredComplaints.isEmpty()) {
            tvEmpty.setText("No complaints found for this status.");
            tvEmpty.setVisibility(TextView.VISIBLE);
            listViewComplaints.setVisibility(ListView.GONE);
        } else {
            tvEmpty.setVisibility(TextView.GONE);
            listViewComplaints.setVisibility(ListView.VISIBLE);

            complaintAdapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    filteredComplaints
            );

            listViewComplaints.setAdapter(complaintAdapter);

            listViewComplaints.setOnItemClickListener(
                    (parent, view, position, id) -> {

                        int selectedComplaintId = filteredIds.get(position);

                        Intent intent = new Intent(
                                MyComplaintsActivity.this,
                                ComplaintDetailsActivity.class
                        );

                        intent.putExtra("USER_ID", userId);
                        intent.putExtra("COMPLAINT_ID", selectedComplaintId);

                        startActivity(intent);
                    });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null && userId != -1) {
            loadComplaints();
        }
    }
}
