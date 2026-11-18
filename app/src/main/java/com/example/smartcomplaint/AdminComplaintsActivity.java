
package com.example.smartcomplaint;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Spinner;
import android.widget.AdapterView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartcomplaint.database.DatabaseHelper;

import java.util.ArrayList;

public class AdminComplaintsActivity extends AppCompatActivity {

    EditText etSearchComplaints;
    Spinner spinnerStatus, spinnerPriority;
    DatabaseHelper databaseHelper;

    ListView lvComplaints;
    TextView tvComplaintCount, tvEmpty;

    ArrayList<String> complaintList;
    ArrayList<Integer> complaintIds;

    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_complaints);

        databaseHelper = new DatabaseHelper(this);

        lvComplaints = findViewById(R.id.lvComplaints);
        tvComplaintCount = findViewById(R.id.tvComplaintCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        etSearchComplaints = findViewById(R.id.etSearchComplaints);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        spinnerPriority = findViewById(R.id.spinnerPriority);

        String[] statuses = {
                "All", "Reported", "Acknowledged",
                "Assigned", "In Progress", "Resolved"
        };

        String[] priorities = {
                "All", "Low", "Medium", "High"
        };

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuses
        );

        statusAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerStatus.setAdapter(statusAdapter);

        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                priorities
        );

        priorityAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerPriority.setAdapter(priorityAdapter);

        complaintList = new ArrayList<>();
        complaintIds = new ArrayList<>();

        adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_2,
                android.R.id.text1,
                complaintList
        ) {
            @Override
            public android.view.View getView(
                    int position,
                    android.view.View convertView,
                    android.view.ViewGroup parent) {

                android.view.View view = super.getView(
                        position, convertView, parent
                );

                TextView line1 = view.findViewById(android.R.id.text1);
                TextView line2 = view.findViewById(android.R.id.text2);

                String[] parts = complaintList.get(position).split("\\n", 2);

                line1.setText(parts[0]);
                line2.setText(parts.length > 1 ? parts[1] : "");

                line1.setTextSize(17);
                line1.setTypeface(
                        null,
                        android.graphics.Typeface.BOLD
                );

                line2.setTextSize(13);

                return view;
            }
        };

        lvComplaints.setAdapter(adapter);
        lvComplaints.setEmptyView(tvEmpty);

        lvComplaints.setOnItemClickListener((parent, view, position, id) -> {

            int complaintId = complaintIds.get(position);

            Intent intent = new Intent(
                    AdminComplaintsActivity.this,
                    ManageComplaintActivity.class
            );

            intent.putExtra("COMPLAINT_ID", complaintId);
            startActivity(intent);
        });

        etSearchComplaints.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                loadComplaints();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        AdapterView.OnItemSelectedListener filterListener =
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id) {
                        loadComplaints();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                };

        spinnerStatus.setOnItemSelectedListener(filterListener);
        spinnerPriority.setOnItemSelectedListener(filterListener);

        loadComplaints();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && adapter != null) {
            loadComplaints();
        }
    }

    private void loadComplaints() {

        complaintList.clear();
        complaintIds.clear();

        String searchText = etSearchComplaints.getText().toString().trim();
        String selectedStatus = spinnerStatus.getSelectedItem().toString();
        String selectedPriority = spinnerPriority.getSelectedItem().toString();

        Cursor cursor = databaseHelper.getFilteredComplaints(
                searchText,
                selectedStatus,
                selectedPriority
        );

        try {

            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("complaint_id")
                );

                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow("title")
                );

                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow("category")
                );

                String priority = cursor.getString(
                        cursor.getColumnIndexOrThrow("priority")
                );

                String status = cursor.getString(
                        cursor.getColumnIndexOrThrow("status")
                );

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("created_at")
                );

                String studentName = cursor.getString(
                        cursor.getColumnIndexOrThrow("student_name")
                );

                String usn = cursor.getString(
                        cursor.getColumnIndexOrThrow("student_usn")
                );

                String assignedTo = cursor.getString(
                        cursor.getColumnIndexOrThrow("assigned_to")
                );

                if (studentName == null) {
                    studentName = "Unknown Student";
                }

                if (usn == null) {
                    usn = "N/A";
                }

                if (assignedTo == null || assignedTo.trim().isEmpty()) {
                    assignedTo = "Not assigned";
                }

                String details =
                        "Student: " + studentName +
                                " (" + usn + ")" +
                                "\nCategory: " + category +
                                " | Priority: " + priority +
                                "\nStatus: " + status +
                                "\nAssigned To: " + assignedTo +
                                "\nDate: " + date;

                complaintIds.add(id);
                complaintList.add(title + "\n" + details);
            }

        } finally {
            cursor.close();
        }

        tvComplaintCount.setText(
                "Total Complaints: " + complaintList.size()
        );

        adapter.notifyDataSetChanged();
    }
}
