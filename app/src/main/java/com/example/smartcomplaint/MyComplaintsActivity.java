
package com.example.smartcomplaint;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smartcomplaint.database.DatabaseHelper;

import java.util.ArrayList;

public class MyComplaintsActivity extends AppCompatActivity {

    ListView listViewComplaints;
    TextView tvEmpty;
    DatabaseHelper databaseHelper;

    int userId;
    ArrayList<Integer> complaintIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_complaints);

        listViewComplaints = findViewById(R.id.listViewComplaints);
        tvEmpty = findViewById(R.id.tvEmpty);

        databaseHelper = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);

        if (userId == -1) {
            finish();
            return;
        }

        loadComplaints();
    }

    private void loadComplaints() {
        ArrayList<String> complaints = new ArrayList<>();
        complaintIds.clear();

        Cursor cursor = databaseHelper.getStudentComplaints(userId);

        try {
            if (cursor != null && cursor.moveToFirst()) {

                do {
                    String title = cursor.getString(
                            cursor.getColumnIndexOrThrow("title"));
                    int complaintId = cursor.getInt(
                            cursor.getColumnIndexOrThrow("complaint_id"));

                    complaintIds.add(complaintId);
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

                    complaints.add(item);

                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        if (complaints.isEmpty()) {
            tvEmpty.setVisibility(TextView.VISIBLE);
            listViewComplaints.setVisibility(ListView.GONE);
        } else {
            tvEmpty.setVisibility(TextView.GONE);
            listViewComplaints.setVisibility(ListView.VISIBLE);

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, complaints);
            listViewComplaints.setAdapter(adapter);
            listViewComplaints.setOnItemClickListener((parent, view, position, id) -> {

                int selectedComplaintId = complaintIds.get(position);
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
