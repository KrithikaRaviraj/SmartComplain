package com.example.studentcomplaint.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.studentcomplaint.R;
import com.example.studentcomplaint.database.DatabaseHelper;
import com.example.studentcomplaint.models.Complaint;
import com.example.studentcomplaint.utils.SessionManager;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReportComplaintActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CAMERA = 101;
    private static final int PERMISSION_REQUEST_LOCATION = 102;

    private TextInputEditText etTitle, etDescription;
    private Spinner spCategory, spPriority;
    private ImageView ivComplaintPhoto;
    private TextView tvRemovePhoto;
    private Button btnCapturePhoto, btnPickGallery, btnCaptureLocation, btnSubmitComplaint;
    private TextView tvLocationDisplay;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private FusedLocationProviderClient fusedLocationClient;

    private int currentUserId = -1;
    private String currentPhotoPath = "";
    private double capturedLatitude = 0.0;
    private double capturedLongitude = 0.0;
    private Uri cameraImageUri;

    // Activity Result Launchers
    private ActivityResultLauncher<Uri> takePictureLauncher;
    private ActivityResultLauncher<String> pickGalleryLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_complaint);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Bind Views
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        spCategory = findViewById(R.id.spCategory);
        spPriority = findViewById(R.id.spPriority);
        ivComplaintPhoto = findViewById(R.id.ivComplaintPhoto);
        tvRemovePhoto = findViewById(R.id.tvRemovePhoto);
        btnCapturePhoto = findViewById(R.id.btnCapturePhoto);
        btnPickGallery = findViewById(R.id.btnPickGallery);
        btnCaptureLocation = findViewById(R.id.btnCaptureLocation);
        tvLocationDisplay = findViewById(R.id.tvLocationDisplay);
        btnSubmitComplaint = findViewById(R.id.btnSubmitComplaint);

        // Retrieve student userId from Intent or Session
        currentUserId = getIntent().getIntExtra("userId", -1);
        if (currentUserId == -1) {
            currentUserId = getIntent().getIntExtra("user_id", -1);
        }
        if (currentUserId == -1) {
            currentUserId = sessionManager.getUserId();
        }

        setupSpinners();
        setupImageLaunchers();

        btnCapturePhoto.setOnClickListener(v -> checkCameraPermissionAndCapture());
        btnPickGallery.setOnClickListener(v -> pickGalleryLauncher.launch("image/*"));
        tvRemovePhoto.setOnClickListener(v -> removePhoto());
        btnCaptureLocation.setOnClickListener(v -> checkLocationPermissionAndCapture());
        btnSubmitComplaint.setOnClickListener(v -> submitComplaint());
    }

    private void setupSpinners() {
        // Category Spinner
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this, R.array.complaint_categories, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        // Priority Spinner
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(
                this, R.array.complaint_priorities, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPriority.setAdapter(priorityAdapter);
        spPriority.setSelection(1); // Default to Medium
    }

    private void setupImageLaunchers() {
        // Camera Launcher
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && currentPhotoPath != null && !currentPhotoPath.isEmpty()) {
                        ivComplaintPhoto.setVisibility(View.VISIBLE);
                        tvRemovePhoto.setVisibility(View.VISIBLE);
                        Bitmap bitmap = BitmapFactory.decodeFile(currentPhotoPath);
                        ivComplaintPhoto.setImageBitmap(bitmap);
                        Toast.makeText(this, "Photo captured successfully", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Gallery Launcher
        pickGalleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        saveGalleryImageLocally(uri);
                    }
                }
        );
    }

    private void checkCameraPermissionAndCapture() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CAMERA);
        } else {
            launchCamera();
        }
    }

    private void launchCamera() {
        try {
            File photoFile = createImageFile();
            if (photoFile != null) {
                cameraImageUri = FileProvider.getUriForFile(
                        this,
                        getApplicationContext().getPackageName() + ".fileprovider",
                        photoFile
                );
                takePictureLauncher.launch(cameraImageUri);
            }
        } catch (IOException ex) {
            Toast.makeText(this, "Error preparing camera file: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "COMPLAINT_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void saveGalleryImageLocally(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            File localFile = createImageFile();
            FileOutputStream outputStream = new FileOutputStream(localFile);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();

            currentPhotoPath = localFile.getAbsolutePath();
            ivComplaintPhoto.setVisibility(View.VISIBLE);
            tvRemovePhoto.setVisibility(View.VISIBLE);
            ivComplaintPhoto.setImageURI(uri);
            Toast.makeText(this, "Photo selected from gallery", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to load selected image", Toast.LENGTH_SHORT).show();
        }
    }

    private void removePhoto() {
        currentPhotoPath = "";
        ivComplaintPhoto.setImageDrawable(null);
        ivComplaintPhoto.setVisibility(View.GONE);
        tvRemovePhoto.setVisibility(View.GONE);
        Toast.makeText(this, "Photo removed", Toast.LENGTH_SHORT).show();
    }

    private void checkLocationPermissionAndCapture() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    PERMISSION_REQUEST_LOCATION);
        } else {
            fetchCurrentLocation();
        }
    }

    private void fetchCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        tvLocationDisplay.setText("Fetching GPS coordinates...");
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                capturedLatitude = location.getLatitude();
                capturedLongitude = location.getLongitude();
                tvLocationDisplay.setText(String.format(Locale.getDefault(), "📍 Lat: %.4f, Lng: %.4f (Captured)", capturedLatitude, capturedLongitude));
                Toast.makeText(this, "Location captured successfully", Toast.LENGTH_SHORT).show();
            } else {
                // If emulator or GPS is cold, set standard college campus coordinates for demo
                capturedLatitude = 12.9716;
                capturedLongitude = 77.5946;
                tvLocationDisplay.setText(String.format(Locale.getDefault(), "📍 Lat: %.4f, Lng: %.4f (Campus Center)", capturedLatitude, capturedLongitude));
                Toast.makeText(this, "Default campus location assigned (GPS was unavailable)", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            capturedLatitude = 12.9716;
            capturedLongitude = 77.5946;
            tvLocationDisplay.setText("📍 Lat: 12.9716, Lng: 77.5946 (Campus Default)");
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                Toast.makeText(this, "Camera permission is required to capture photos", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == PERMISSION_REQUEST_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission is required to capture incident location", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void submitComplaint() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String category = spCategory.getSelectedItem().toString();
        String priority = spPriority.getSelectedItem().toString();
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";

        // Student-side Form Validation
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Please provide a complaint title");
            etTitle.requestFocus();
            return;
        }

        if (spCategory.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a valid complaint category", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Please describe the issue in detail");
            etDescription.requestFocus();
            return;
        }

        int studentId = currentUserId != -1 ? currentUserId : sessionManager.getUserId();
        if (studentId == -1) {
            studentId = 1; // Default demo student fallback
        }

        Complaint complaint = new Complaint();
        complaint.setUserId(studentId);
        complaint.setTitle(title);
        complaint.setCategory(category);
        complaint.setDescription(description);
        complaint.setPriority(priority);
        complaint.setPhotoPath(currentPhotoPath);
        complaint.setLatitude(capturedLatitude);
        complaint.setLongitude(capturedLongitude);

        long complaintId = dbHelper.insertComplaint(complaint);

        if (complaintId != -1) {
            Toast.makeText(this, "Complaint #" + complaintId + " submitted successfully!", Toast.LENGTH_LONG).show();
            finish(); // Return to Student Dashboard
        } else {
            Toast.makeText(this, "Failed to submit complaint. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
