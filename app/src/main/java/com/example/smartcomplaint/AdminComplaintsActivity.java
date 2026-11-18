
package com.example.smartcomplaint;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartcomplaint.database.DatabaseHelper;

import java.util.ArrayList;

public class AdminComplaintsActivity extends AppCompatActivity {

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

        complaintList = new ArrayList<>();
        complaintIds = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_2,
                android.R.id.text1,
                complaintList
        );

        // Use a custom adapter below to display two lines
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
                        position, convertView, parent);

                TextView line1 = view.findViewById(android.R.id.text1);
                TextView line2 = view.findViewById(android.R.id.text2);

                String[] parts = complaintList.get(position).split("\\n", 2);
                line1.setText(parts[0]);
                line2.setText(parts.length > 1 ? parts[1] : "");
                line1.setTextSize(17);
                line1.setTypeface(null, android.graphics.Typeface.BOLD);
                line2.setTextSize(13);
                return view;
            }
        };
        lvComplaints.setAdapter(adapter);
        lvComplaints.setEmptyView(tvEmpty);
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
        Cursor cursor = databaseHelper.getAllComplaints();
        try {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("complaint_id"));
                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                String priority = cursor.getString(cursor.getColumnIndexOrThrow("priority"));
                String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("created_at"));
                String studentName = cursor.getString(cursor.getColumnIndexOrThrow("student_name"));
                String usn = cursor.getString(cursor.getColumnIndexOrThrow("student_usn"));
                if (studentName == null) {
                    studentName = "Unknown Student";
                }
                if (usn == null) {
                    usn = "N/A";
                }
                String details =
                        "Student: " + studentName +
                                " (" + usn + ")" +
                                "\nCategory: " + category +
                                " | Priority: " + priority +
                                "\nStatus: " + status +
                                " | Date: " + date;
                complaintIds.add(id);
                complaintList.add(title + "\n" + details);
            }
        } finally {
            cursor.close();
        }
        tvComplaintCount.setText(
                "Total Complaints: " + complaintList.size());
        adapter.notifyDataSetChanged();
    }
}
