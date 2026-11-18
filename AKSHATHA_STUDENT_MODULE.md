# 🎓 Akshatha's Student Module Documentation & Viva Guide

This document covers all 9 features implemented for **Member 1 (Akshatha)** in the Smart Student Complaint Management System.

---

## 📋 Feature Breakdown & Implementation Details

### 1. Student Dashboard (`StudentDashboardActivity.java`)
* **Layout:** [activity_student_dashboard.xml](file:///c:/Users/ranji/Desktop/AJ/app/src/main/res/layout/activity_student_dashboard.xml)
* **Logic:** [StudentDashboardActivity.java](file:///c:/Users/ranji/Desktop/AJ/app/src/main/java/com/example/studentcomplaint/activities/StudentDashboardActivity.java)
* **What it does:**
  * Displays personalized greeting (`Welcome, <Student Name>`).
  * Features high-visibility **[ + Report New Complaint ]** button.
  * Shows **real-time 2x2 statistics grid**:
    * **Total Lodged** (Total count)
    * **Pending Review** (Reported + Acknowledged)
    * **In Progress** (Assigned + In Progress)
    * **Resolved** (Completed issues)
  * Dynamic auto-refresh via `onResume()` whenever the student returns from lodging a complaint.
  * Flexible integration: accepts `userId` either passed via `Intent.putExtra("userId", id)` from Krithika's Login or from local `SessionManager`.

---

### 2. Report Complaint Form (`ReportComplaintActivity.java`)
* **Layout:** [activity_report_complaint.xml](file:///c:/Users/ranji/Desktop/AJ/app/src/main/res/layout/activity_report_complaint.xml)
* **Logic:** [ReportComplaintActivity.java](file:///c:/Users/ranji/Desktop/AJ/app/src/main/java/com/example/studentcomplaint/activities/ReportComplaintActivity.java)
* **Form Fields:**
  * **Title:** e.g., *"Water leakage in Block B Room 204"*
  * **Category (Spinner):** Electrical, Plumbing, Infrastructure, Classroom & Lab, Hostel, Mess & Canteen, Cleanliness, Other.
  * **Priority (Spinner):** Low, Medium, High.
  * **Description (Multiline EditText):** Full details about the issue.

---

### 3. Camera / Photo Picker
* **What it does:**
  * Uses modern Android `ActivityResultLauncher` (`ActivityResultContracts.TakePicture` and `ActivityResultContracts.GetContent`).
  * Full camera resolution captured using Android `FileProvider` (`com.example.studentcomplaint.fileprovider`).
  * Saves temporary photo in app's internal pictures directory (`getExternalFilesDir(Environment.DIRECTORY_PICTURES)`).
  * Instant photo preview inside `ivComplaintPhoto`.
  * **"❌ Remove Photo"** option allows the student to discard and retake before submitting.

---

### 4. Location Capture (GPS)
* **What it does:**
  * Integrated with Google Play Services `FusedLocationProviderClient`.
  * Checks runtime permissions (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`).
  * Captures real-time **Latitude** and **Longitude**.
  * Fallback mechanism for cold-start GPS or emulator testing.
  * Displays captured coordinates on screen (`📍 Lat: 12.9716, Lng: 77.5946`).

---

### 5. Student-side Validation
* **What it checks:**
  * Title cannot be blank (`etTitle.setError(...)`).
  * Category must be selected (cannot stay on index 0 "Select Category").
  * Description cannot be blank (`etDescription.setError(...)`).
  * Alerts user with contextual Toast messages and error highlights.

---

### 6. Submit Complaint & Database Operations
* **What it does:**
  * Bundles data into a `Complaint` object.
  * Calls `dbHelper.insertComplaint(complaint)`.
  * Automatically sets initial status to **`Reported`** and default assignment to **`Unassigned`**.
  * Logs the first status record in `StatusHistory` with timestamp.
  * Displays success confirmation Toast and navigates back to Dashboard.

---

### 7. My Complaints (`MyComplaintsActivity.java`)
* **Layout:** [activity_my_complaints.xml](file:///c:/Users/ranji/Desktop/AJ/app/src/main/res/layout/activity_my_complaints.xml)
* **Adapter:** [ComplaintAdapter.java](file:///c:/Users/ranji/Desktop/AJ/app/src/main/java/com/example/studentcomplaint/adapters/ComplaintAdapter.java)
* **Card Item:** [item_complaint.xml](file:///c:/Users/ranji/Desktop/AJ/app/src/main/res/layout/item_complaint.xml)
* **Features:**
  * Lists only complaints filed by the currently logged-in student.
  * Interactive **Filter Chips**: Filter by **All**, **Pending**, **In Progress**, or **Resolved**.
  * Informative empty-state view when no complaints match.
  * Colored priority badges (Green for Low, Orange for Medium, Red for High).
  * Colored status pills matching workflow state.
  * Extended Floating Action Button (**[ + New Complaint ]**) for fast lodging.

---

### 8. Complaint Tracking & Progress Timeline (`ComplaintDetailsActivity.java`)
* **Layout:** [activity_complaint_details.xml](file:///c:/Users/ranji/Desktop/AJ/app/src/main/res/layout/activity_complaint_details.xml)
* **Adapter:** [StatusHistoryAdapter.java](file:///c:/Users/ranji/Desktop/AJ/app/src/main/java/com/example/studentcomplaint/adapters/StatusHistoryAdapter.java)
* **Features:**
  * Header with unique Complaint ID and status badge.
  * Full problem description and "Assigned To" staff info.
  * High-res attached photo evidence card.
  * Geo-location coordinates card with **[ 🗺️ View on Maps ]** button (launches Google Maps navigation intent).
  * **Vertical Status Timeline**: Shows chronological updates from SQLite `StatusHistory` (*Reported → Acknowledged → Assigned → In Progress → Resolved*) with admin remarks and timestamps.

---

## 🎤 Sample Viva / Evaluation Questions

1. **How do you pass data from Student Dashboard to Details?**
   * *Answer:* When a card in `MyComplaintsActivity` is clicked, the `complaint_id` is passed via `Intent.putExtra("complaint_id", complaint.getComplaintId())`, and `ComplaintDetailsActivity` queries the SQLite database for full history.
2. **Why use `FileProvider` for the Camera?**
   * *Answer:* Since Android 7.0 (API 24), passing `file://` URIs outside package boundaries triggers `FileUriExposedException`. `FileProvider` securely generates `content://` URIs with granted temporary permissions.
3. **How does real-time status count updating work?**
   * *Answer:* `loadComplaintSummary()` runs inside `onResume()` of `StudentDashboardActivity`, so whenever a new complaint is lodged or status is modified in SQLite, the cards update immediately upon returning.
