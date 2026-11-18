package com.example.studentcomplaint.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studentcomplaint.models.Complaint;
import com.example.studentcomplaint.models.StatusHistory;
import com.example.studentcomplaint.models.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "student_complaints.db";
    private static final int DATABASE_VERSION = 1;

    // USERS Table
    public static final String TABLE_USERS = "Users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_ROLE = "role"; // "student" or "admin"
    public static final String COL_USER_PHONE = "phone";
    public static final String COL_USER_CREATED_AT = "created_at";

    // COMPLAINTS Table
    public static final String TABLE_COMPLAINTS = "Complaints";
    public static final String COL_COMPLAINT_ID = "complaint_id";
    public static final String COL_COMPLAINT_USER_ID = "user_id";
    public static final String COL_COMPLAINT_TITLE = "title";
    public static final String COL_COMPLAINT_CATEGORY = "category";
    public static final String COL_COMPLAINT_DESCRIPTION = "description";
    public static final String COL_COMPLAINT_PRIORITY = "priority";
    public static final String COL_COMPLAINT_PHOTO_PATH = "photo_path";
    public static final String COL_COMPLAINT_LATITUDE = "latitude";
    public static final String COL_COMPLAINT_LONGITUDE = "longitude";
    public static final String COL_COMPLAINT_STATUS = "status";
    public static final String COL_COMPLAINT_ASSIGNED_TO = "assigned_to";
    public static final String COL_COMPLAINT_CREATED_AT = "created_at";

    // STATUS HISTORY Table
    public static final String TABLE_STATUS_HISTORY = "StatusHistory";
    public static final String COL_HISTORY_ID = "history_id";
    public static final String COL_HIST_COMPLAINT_ID = "complaint_id";
    public static final String COL_HIST_STATUS = "status";
    public static final String COL_HIST_REMARKS = "remarks";
    public static final String COL_HIST_UPDATED_AT = "updated_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT NOT NULL, " +
                COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_USER_PASSWORD + " TEXT NOT NULL, " +
                COL_USER_ROLE + " TEXT NOT NULL DEFAULT 'student', " +
                COL_USER_PHONE + " TEXT, " +
                COL_USER_CREATED_AT + " TEXT" +
                ");";

        // Create Complaints Table
        String createComplaintsTable = "CREATE TABLE " + TABLE_COMPLAINTS + " (" +
                COL_COMPLAINT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_COMPLAINT_USER_ID + " INTEGER NOT NULL, " +
                COL_COMPLAINT_TITLE + " TEXT NOT NULL, " +
                COL_COMPLAINT_CATEGORY + " TEXT NOT NULL, " +
                COL_COMPLAINT_DESCRIPTION + " TEXT NOT NULL, " +
                COL_COMPLAINT_PRIORITY + " TEXT NOT NULL DEFAULT 'Medium', " +
                COL_COMPLAINT_PHOTO_PATH + " TEXT, " +
                COL_COMPLAINT_LATITUDE + " REAL DEFAULT 0.0, " +
                COL_COMPLAINT_LONGITUDE + " REAL DEFAULT 0.0, " +
                COL_COMPLAINT_STATUS + " TEXT NOT NULL DEFAULT 'Reported', " +
                COL_COMPLAINT_ASSIGNED_TO + " TEXT DEFAULT 'Unassigned', " +
                COL_COMPLAINT_CREATED_AT + " TEXT, " +
                "FOREIGN KEY(" + COL_COMPLAINT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + ")" +
                ");";

        // Create Status History Table
        String createHistoryTable = "CREATE TABLE " + TABLE_STATUS_HISTORY + " (" +
                COL_HISTORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_HIST_COMPLAINT_ID + " INTEGER NOT NULL, " +
                COL_HIST_STATUS + " TEXT NOT NULL, " +
                COL_HIST_REMARKS + " TEXT, " +
                COL_HIST_UPDATED_AT + " TEXT, " +
                "FOREIGN KEY(" + COL_HIST_COMPLAINT_ID + ") REFERENCES " + TABLE_COMPLAINTS + "(" + COL_COMPLAINT_ID + ")" +
                ");";

        db.execSQL(createUsersTable);
        db.execSQL(createComplaintsTable);
        db.execSQL(createHistoryTable);

        // Insert Default Admin & Sample Student for immediate testing
        String now = getCurrentDateTime();
        db.execSQL("INSERT INTO " + TABLE_USERS + " (" +
                COL_USER_NAME + ", " + COL_USER_EMAIL + ", " + COL_USER_PASSWORD + ", " + COL_USER_ROLE + ", " + COL_USER_PHONE + ", " + COL_USER_CREATED_AT +
                ") VALUES ('College Admin', 'admin@college.edu', 'admin123', 'admin', '9876543210', '" + now + "');");

        db.execSQL("INSERT INTO " + TABLE_USERS + " (" +
                COL_USER_NAME + ", " + COL_USER_EMAIL + ", " + COL_USER_PASSWORD + ", " + COL_USER_ROLE + ", " + COL_USER_PHONE + ", " + COL_USER_CREATED_AT +
                ") VALUES ('Akshatha Student', 'student@college.edu', 'student123', 'student', '9876543211', '" + now + "');");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STATUS_HISTORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPLAINTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    // ==========================================
    // USER OPERATIONS
    // ==========================================

    public long registerUser(String name, String email, String password, String role, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, name.trim());
        values.put(COL_USER_EMAIL, email.trim().toLowerCase());
        values.put(COL_USER_PASSWORD, password.trim());
        values.put(COL_USER_ROLE, role.trim().toLowerCase());
        values.put(COL_USER_PHONE, phone != null ? phone.trim() : "");
        values.put(COL_USER_CREATED_AT, getCurrentDateTime());

        return db.insert(TABLE_USERS, null, values);
    }

    public User authenticateUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{email.trim().toLowerCase(), password.trim()},
                null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ROLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PHONE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_CREATED_AT))
            );
            cursor.close();
        }
        return user;
    }

    public boolean isEmailRegistered(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USER_EMAIL + "=?", new String[]{email.trim().toLowerCase()},
                null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return exists;
    }

    // ==========================================
    // COMPLAINT OPERATIONS (STUDENT MODULE)
    // ==========================================

    public long insertComplaint(Complaint complaint) {
        SQLiteDatabase db = this.getWritableDatabase();
        String timestamp = getCurrentDateTime();

        ContentValues values = new ContentValues();
        values.put(COL_COMPLAINT_USER_ID, complaint.getUserId());
        values.put(COL_COMPLAINT_TITLE, complaint.getTitle());
        values.put(COL_COMPLAINT_CATEGORY, complaint.getCategory());
        values.put(COL_COMPLAINT_DESCRIPTION, complaint.getDescription());
        values.put(COL_COMPLAINT_PRIORITY, complaint.getPriority());
        values.put(COL_COMPLAINT_PHOTO_PATH, complaint.getPhotoPath());
        values.put(COL_COMPLAINT_LATITUDE, complaint.getLatitude());
        values.put(COL_COMPLAINT_LONGITUDE, complaint.getLongitude());
        values.put(COL_COMPLAINT_STATUS, "Reported");
        values.put(COL_COMPLAINT_ASSIGNED_TO, "Unassigned");
        values.put(COL_COMPLAINT_CREATED_AT, timestamp);

        long complaintId = db.insert(TABLE_COMPLAINTS, null, values);

        if (complaintId != -1) {
            // Automatically log the initial status in StatusHistory
            addStatusHistory((int) complaintId, "Reported", "Complaint submitted by student.");
        }

        return complaintId;
    }

    public List<Complaint> getComplaintsByUserId(int userId) {
        List<Complaint> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_COMPLAINTS, null,
                COL_COMPLAINT_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, COL_COMPLAINT_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(extractComplaint(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public Complaint getComplaintById(int complaintId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_COMPLAINTS, null,
                COL_COMPLAINT_ID + "=?", new String[]{String.valueOf(complaintId)},
                null, null, null);

        Complaint complaint = null;
        if (cursor != null && cursor.moveToFirst()) {
            complaint = extractComplaint(cursor);
            cursor.close();
        }
        return complaint;
    }

    public Map<String, Integer> getStudentComplaintCounts(int userId) {
        Map<String, Integer> counts = new HashMap<>();
        counts.put("total", 0);
        counts.put("pending", 0);
        counts.put("in_progress", 0);
        counts.put("resolved", 0);

        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_COMPLAINT_STATUS + ", COUNT(*) as count FROM " +
                TABLE_COMPLAINTS + " WHERE " + COL_COMPLAINT_USER_ID + "=? GROUP BY " + COL_COMPLAINT_STATUS;

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        int total = 0;

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String status = cursor.getString(0);
                int count = cursor.getInt(1);
                total += count;

                if ("Reported".equalsIgnoreCase(status) || "Acknowledged".equalsIgnoreCase(status)) {
                    counts.put("pending", counts.get("pending") + count);
                } else if ("Assigned".equalsIgnoreCase(status) || "In Progress".equalsIgnoreCase(status)) {
                    counts.put("in_progress", counts.get("in_progress") + count);
                } else if ("Resolved".equalsIgnoreCase(status)) {
                    counts.put("resolved", counts.get("resolved") + count);
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        counts.put("total", total);
        return counts;
    }

    // ==========================================
    // STATUS HISTORY OPERATIONS
    // ==========================================

    public long addStatusHistory(int complaintId, String status, String remarks) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_HIST_COMPLAINT_ID, complaintId);
        values.put(COL_HIST_STATUS, status);
        values.put(COL_HIST_REMARKS, remarks);
        values.put(COL_HIST_UPDATED_AT, getCurrentDateTime());
        return db.insert(TABLE_STATUS_HISTORY, null, values);
    }

    public List<StatusHistory> getStatusHistoryByComplaintId(int complaintId) {
        List<StatusHistory> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_STATUS_HISTORY, null,
                COL_HIST_COMPLAINT_ID + "=?", new String[]{String.valueOf(complaintId)},
                null, null, COL_HISTORY_ID + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                StatusHistory sh = new StatusHistory(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_HISTORY_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_HIST_COMPLAINT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_STATUS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_REMARKS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_UPDATED_AT))
                );
                list.add(sh);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    // ==========================================
    // ADMIN OPERATIONS (For Krithika's integration)
    // ==========================================

    public List<Complaint> getAllComplaints() {
        List<Complaint> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_COMPLAINTS, null, null, null, null, null, COL_COMPLAINT_ID + " DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(extractComplaint(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public int updateComplaintStatus(int complaintId, String newStatus, String assignedTo, String remarks) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_COMPLAINT_STATUS, newStatus);
        if (assignedTo != null && !assignedTo.isEmpty()) {
            values.put(COL_COMPLAINT_ASSIGNED_TO, assignedTo);
        }

        int rows = db.update(TABLE_COMPLAINTS, values, COL_COMPLAINT_ID + "=?", new String[]{String.valueOf(complaintId)});
        if (rows > 0) {
            addStatusHistory(complaintId, newStatus, remarks);
        }
        return rows;
    }

    private Complaint extractComplaint(Cursor cursor) {
        return new Complaint(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_COMPLAINT_ID)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_COMPLAINT_USER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_COMPLAINT_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_COMPLAINT_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_COMPLAINT_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_COMPLAINT_PRIORITY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_COMPLAINT_PHOTO_PATH)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_COMPLAINT_LATITUDE)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_COMPLAINT_LONGITUDE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_COMPLAINT_STATUS)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_COMPLAINT_ASSIGNED_TO)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_COMPLAINT_CREATED_AT))
        );
    }
}
