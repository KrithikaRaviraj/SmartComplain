package com.example.studentcomplaint.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentcomplaint.R;
import com.example.studentcomplaint.adapters.StatusHistoryAdapter;
import com.example.studentcomplaint.database.DatabaseHelper;
import com.example.studentcomplaint.models.Complaint;
import com.example.studentcomplaint.models.StatusHistory;

import java.io.File;
import java.util.List;
import java.util.Locale;

public class ComplaintDetailsActivity extends AppCompatActivity {

    private TextView tvDetailComplaintId, tvDetailStatus, tvDetailTitle, tvDetailCategory;
    private TextView tvDetailPriority, tvDetailDate, tvDetailDescription, tvDetailAssignedTo, tvDetailCoordinates;
    private ImageView ivDetailPhoto;
    private MaterialCardView cardPhotoEvidence, cardLocationDetails;
    private Button btnOpenMaps;
    private RecyclerView rvStatusTimeline;

    private DatabaseHelper dbHelper;
    private int complaintId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_details);

        dbHelper = new DatabaseHelper(this);
        complaintId = getIntent().getIntExtra("complaint_id", -1);

        if (complaintId == -1) {
            Toast.makeText(this, "Complaint not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindViews();
        loadComplaintData();
    }

    private void bindViews() {
        tvDetailComplaintId = findViewById(R.id.tvDetailComplaintId);
        tvDetailStatus = findViewById(R.id.tvDetailStatus);
        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailCategory = findViewById(R.id.tvDetailCategory);
        tvDetailPriority = findViewById(R.id.tvDetailPriority);
        tvDetailDate = findViewById(R.id.tvDetailDate);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        tvDetailAssignedTo = findViewById(R.id.tvDetailAssignedTo);
        tvDetailCoordinates = findViewById(R.id.tvDetailCoordinates);

        ivDetailPhoto = findViewById(R.id.ivDetailPhoto);
        cardPhotoEvidence = findViewById(R.id.cardPhotoEvidence);
        cardLocationDetails = findViewById(R.id.cardLocationDetails);
        btnOpenMaps = findViewById(R.id.btnOpenMaps);
        rvStatusTimeline = findViewById(R.id.rvStatusTimeline);

        rvStatusTimeline.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadComplaintData() {
        Complaint complaint = dbHelper.getComplaintById(complaintId);
        if (complaint == null) {
            Toast.makeText(this, "Unable to load complaint details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDetailComplaintId.setText(String.format(Locale.getDefault(), "Complaint #%d", complaint.getComplaintId()));
        tvDetailTitle.setText(complaint.getTitle());
        tvDetailCategory.setText(complaint.getCategory());
        tvDetailPriority.setText("Priority: " + complaint.getPriority());
        tvDetailDate.setText(complaint.getCreatedAt());
        tvDetailDescription.setText(complaint.getDescription());
        tvDetailAssignedTo.setText("Assigned To: " + complaint.getAssignedTo());

        // Status pill & color
        String status = complaint.getStatus();
        tvDetailStatus.setText(status);
        int statusColor;
        if ("Resolved".equalsIgnoreCase(status)) {
            statusColor = ContextCompat.getColor(this, R.color.status_resolved);
        } else if ("In Progress".equalsIgnoreCase(status) || "Assigned".equalsIgnoreCase(status)) {
            statusColor = ContextCompat.getColor(this, R.color.status_in_progress);
        } else if ("Acknowledged".equalsIgnoreCase(status)) {
            statusColor = ContextCompat.getColor(this, R.color.status_acknowledged);
        } else if ("Rejected".equalsIgnoreCase(status)) {
            statusColor = ContextCompat.getColor(this, R.color.status_rejected);
        } else {
            statusColor = ContextCompat.getColor(this, R.color.status_reported);
        }
        tvDetailStatus.setBackgroundTintList(ColorStateList.valueOf(statusColor));

        // Photo handling
        String photoPath = complaint.getPhotoPath();
        if (photoPath != null && !photoPath.trim().isEmpty() && new File(photoPath).exists()) {
            cardPhotoEvidence.setVisibility(View.VISIBLE);
            Bitmap bitmap = BitmapFactory.decodeFile(photoPath);
            ivDetailPhoto.setImageBitmap(bitmap);
        } else {
            cardPhotoEvidence.setVisibility(View.GONE);
        }

        // Location handling
        double lat = complaint.getLatitude();
        double lng = complaint.getLongitude();
        if (lat != 0.0 || lng != 0.0) {
            cardLocationDetails.setVisibility(View.VISIBLE);
            tvDetailCoordinates.setText(String.format(Locale.getDefault(), "Lat: %.4f, Lng: %.4f", lat, lng));
            btnOpenMaps.setOnClickListener(v -> {
                String uriString = String.format(Locale.ENGLISH, "geo:%f,%f?q=%f,%f(%s)", lat, lng, lat, lng, Uri.encode(complaint.getTitle()));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriString));
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    // Open in browser if map app is not present
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=" + lat + "," + lng));
                    startActivity(browserIntent);
                }
            });
        } else {
            cardLocationDetails.setVisibility(View.GONE);
        }

        // Load Status Timeline History
        List<StatusHistory> historyList = dbHelper.getStatusHistoryByComplaintId(complaintId);
        StatusHistoryAdapter timelineAdapter = new StatusHistoryAdapter(this, historyList);
        rvStatusTimeline.setAdapter(timelineAdapter);
    }
}
