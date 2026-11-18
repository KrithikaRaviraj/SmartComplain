# Smart Student Complaint Management System

A native Android application built with **Java**, **XML**, and **SQLite** for college grievance management.

---

## 👩‍💻 Student Module Implementation (Akshatha)

This repository contains the complete frontend, application logic, and student-side SQLite operations for the Student Module:

1. **Authentication & Session:**
   - [LoginActivity.java](file:///c:/Users/ranji/Desktop/AJ/app/src/main/java/com/example/studentcomplaint/activities/LoginActivity.java)
   - [RegisterActivity.java](file:///c:/Users/ranji/Desktop/AJ/app/src/main/java/com/example/studentcomplaint/activities/RegisterActivity.java)
   - [SessionManager.java](file:///c:/Users/ranji/Desktop/AJ/app/src/main/java/com/example/studentcomplaint/utils/SessionManager.java)
   - Student validation on email, phone (10 digits), and password strength.

2. **Student Dashboard:**
   - [StudentDashboardActivity.java](file:///c:/Users/ranji/Desktop/AJ/app/src/main/java/com/example/studentcomplaint/activities/StudentDashboardActivity.java)
   - [activity_student_dashboard.xml](file:///c:/Users/ranji/Desktop/AJ/app/src/main/res/layout/activity_student_dashboard.xml)
   - Shows welcome greeting, quick-action **Report Complaint** button, and real-time count cards (*Total, Pending, In Progress, Resolved*).

3. **Report Complaint Form:**
   - [ReportComplaintActivity.java](file:///c:/Users/ranji/Desktop/AJ/app/src/main/java/com/example/studentcomplaint/activities/ReportComplaintActivity.java)
   - [activity_report_complaint.xml](file:///c:/Users/ranji/Desktop/AJ/app/src/main/res/layout/activity_report_complaint.xml)
   - **Fields:** Title, Category dropdown, Priority dropdown, Description.
   - **Camera / Gallery:** Full resolution image capture via `FileProvider` and local storage preview.
   - **GPS / Location:** Automatic coordinate capture (`latitude`, `longitude`) with `FusedLocationProviderClient`.
   - Comprehensive form validation before submission.

4. **Complaint History & Tracking:**
   - [MyComplaintsActivity.java](file:///c:/Users/ranji/Desktop/AJ/app/src/main/java/com/example/studentcomplaint/activities/MyComplaintsActivity.java)
   - [ComplaintDetailsActivity.java](file:///c:/Users/ranji/Desktop/AJ/app/src/main/java/com/example/studentcomplaint/activities/ComplaintDetailsActivity.java)
   - Status tracking timeline (*Reported → Acknowledged → Assigned → In Progress → Resolved*).
   - "Open in Maps" button to view exact incident coordinates.

---

## 🗄️ SQLite Database Structure (`DatabaseHelper.java`)

Located at [DatabaseHelper.java](file:///c:/Users/ranji/Desktop/AJ/app/src/main/java/com/example/studentcomplaint/database/DatabaseHelper.java).

Three interconnected tables:
1. **`Users`**: `id`, `name`, `email`, `password`, `role`, `phone`, `created_at`
2. **`Complaints`**: `complaint_id`, `user_id`, `title`, `category`, `description`, `priority`, `photo_path`, `latitude`, `longitude`, `status`, `assigned_to`, `created_at`
3. **`StatusHistory`**: `history_id`, `complaint_id`, `status`, `remarks`, `updated_at`

### Pre-seeded Demo Credentials:
- **Student Account:**
  - Email: `student@college.edu`
  - Password: `student123`
- **Admin Account:**
  - Email: `admin@college.edu`
  - Password: `admin123`

---

## 🚀 How to Open & Run in Android Studio

1. Open **Android Studio**.
2. Click **Open** (or `File -> Open`).
3. Select this folder: `c:\Users\ranji\Desktop\AJ`.
4. Allow Android Studio to sync Gradle and download dependencies (`compileSdk 34`).
5. Run the app on your Android Emulator or connected physical phone!

---

## 🤝 Admin Module Integration (For Krithika)

All database query methods Krithika needs are already prepared inside `DatabaseHelper.java`:
- `dbHelper.getAllComplaints()` &rarr; Fetches all complaints across all students.
- `dbHelper.updateComplaintStatus(complaintId, newStatus, assignedTo, remarks)` &rarr; Updates status and automatically logs a timestamped entry in `StatusHistory`.
