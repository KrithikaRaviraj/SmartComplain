
package com.example.smartcomplaint.database;

import android.database.Cursor;
import java.util.Arrays;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.sqlite.SQLiteConstraintException;
import java.util.ArrayList;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import android.util.Base64;
import android.database.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "SmartComplaint.db";
    private static final int DATABASE_VERSION = 1;
    public static final String TABLE_USERS = "Users";
    public static final String TABLE_COMPLAINTS = "Complaints";
    public static final String TABLE_STATUS_HISTORY = "StatusHistory";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // 1. Users table
        String createUsersTable =
                "CREATE TABLE " + TABLE_USERS + " (" +
                        "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "usn TEXT UNIQUE, " +
                        "email TEXT NOT NULL UNIQUE, " +
                        "password_hash TEXT NOT NULL, " +
                        "role TEXT NOT NULL CHECK(role IN ('Student', 'Admin'))" +
                        ")";
        db.execSQL(createUsersTable);

        // 2. Complaints table
        String createComplaintsTable =
                "CREATE TABLE " + TABLE_COMPLAINTS + " (" +
                        "complaint_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id INTEGER NOT NULL, " +
                        "title TEXT NOT NULL, " +
                        "category TEXT NOT NULL, " +
                        "description TEXT NOT NULL, " +
                        "priority TEXT NOT NULL, " +
                        "photo_path TEXT, " +
                        "latitude REAL, " +
                        "longitude REAL, " +
                        "status TEXT NOT NULL DEFAULT 'Reported', " +
                        "assigned_to TEXT, " +
                        "created_at TEXT NOT NULL, " +
                        "FOREIGN KEY(user_id) REFERENCES Users(user_id)" +
                        ")";
        db.execSQL(createComplaintsTable);

        // 3. Status History table
        String createStatusHistoryTable =
                "CREATE TABLE " + TABLE_STATUS_HISTORY + " (" +
                        "history_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "complaint_id INTEGER NOT NULL, " +
                        "old_status TEXT, " +
                        "new_status TEXT NOT NULL, " +
                        "remarks TEXT, " +
                        "updated_at TEXT NOT NULL, " +
                        "FOREIGN KEY(complaint_id) " +
                        "REFERENCES Complaints(complaint_id) ON DELETE CASCADE" +
                        ")";

        db.execSQL(createStatusHistoryTable);

        // Indexes for faster searching
        db.execSQL("CREATE INDEX idx_complaints_user " + "ON Complaints(user_id)");
        db.execSQL("CREATE INDEX idx_complaints_status " + "ON Complaints(status)"
        );
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    // Register a new student
    public long registerStudent(String name, String usn, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        String passwordHash = hashPassword(password);
        if (passwordHash == null) {
            return -2; // Password hashing failed
        }
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("usn", usn);
        values.put("email", email.trim().toLowerCase(java.util.Locale.ROOT));
        values.put("password_hash", passwordHash);
        values.put("role", "Student");
        try {
            return db.insertOrThrow(TABLE_USERS, null, values);
        } catch (SQLiteConstraintException e) {
            return -1; // Duplicate email or USN
        }
    }

    // Generate a salted password hash
    private String hashPassword(String password) {
        try {
            byte[] salt = new byte[16];
            SecureRandom random = new SecureRandom();
            random.nextBytes(salt);
            int iterations = 120000;
            KeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    iterations,
                    256
            );
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            String encodedSalt = Base64.encodeToString(salt, Base64.NO_WRAP);
            String encodedHash = Base64.encodeToString(hash, Base64.NO_WRAP);
            return iterations + ":" + encodedSalt + ":" + encodedHash;
        } catch (Exception e) {
            return null;
        }
    }

    public int loginUser(String email, String password, String expectedRole) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{"user_id", "password_hash", "role"},
                "email = ?",
                new String[]{email.trim().toLowerCase(java.util.Locale.ROOT)},
                null,
                null,
                null
        );

        try {
            if (!cursor.moveToFirst()) {
                return -1;
            }
            int userId = cursor.getInt(cursor.getColumnIndexOrThrow("user_id"));
            String storedHash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash"));
            String storedRole = cursor.getString(cursor.getColumnIndexOrThrow("role"));

            if (!storedRole.equals(expectedRole)) {
                return -3;
            }
            if (!verifyPassword(password, storedHash)) {
                return -2;
            }
            return userId;
        } finally {
            cursor.close();
        }
    }

    // Verify entered password using the original stored salt
    private boolean verifyPassword(String password, String storedHash) {
        try {
            String[] parts = storedHash.split(":");
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.decode(parts[1], Base64.NO_WRAP);
            byte[] originalHash = Base64.decode(parts[2], Base64.NO_WRAP);
            KeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    iterations,
                    256
            );

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            byte[] enteredHash = factory.generateSecret(spec).getEncoded();
            return java.security.MessageDigest.isEqual(originalHash, enteredHash);
        } catch (Exception e) {
            return false;
        }
    }
    public void ensureDefaultAdmin() {
        SQLiteDatabase db = this.getWritableDatabase();
        String adminEmail = "admin@smartcomplaint.com";
        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{"user_id"},
                "email = ?",
                new String[]{adminEmail},
                null,
                null,
                null
        );
        boolean adminExists = cursor.moveToFirst();
        cursor.close();
        if (!adminExists) {
            ContentValues values = new ContentValues();
            values.put("name", "System Administrator");
            values.put("usn", (String) null);
            values.put("email", adminEmail);
            values.put("password_hash", hashPassword("Admin@123"));
            values.put("role", "Admin");
            db.insert(TABLE_USERS, null, values);
        }
    }
    public int getTotalComplaints() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_COMPLAINTS,
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // Get complaint count by status
    public int getComplaintCountByStatus(String status) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_COMPLAINTS + " WHERE status = ?",
                new String[]{status}
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // Retrieve all complaints submitted by students
    public Cursor getFilteredComplaints(
            String searchText,
            String status,
            String priority) {

        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT c.complaint_id, c.title, c.category, " +
                        "c.priority, c.status, c.created_at, c.assigned_to, " +
                        "u.name AS student_name, u.usn AS student_usn " +
                        "FROM Complaints c " +
                        "LEFT JOIN Users u ON c.user_id = u.user_id " +
                        "WHERE (c.title LIKE ? OR u.name LIKE ? " +
                        "OR u.usn LIKE ? OR c.category LIKE ?) ";

        ArrayList<String> args = new ArrayList<>();

        String search = "%" + searchText + "%";

        args.add(search);
        args.add(search);
        args.add(search);
        args.add(search);

        if (!status.equals("All")) {
            query += "AND c.status = ? ";
            args.add(status);
        }

        if (!priority.equals("All")) {
            query += "AND c.priority = ? ";
            args.add(priority);
        }

        query += "ORDER BY c.complaint_id DESC";

        return db.rawQuery(query, args.toArray(new String[0]));
    }

    // Get complaint by ID
    public Cursor getComplaintById(int complaintId) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM Complaints WHERE complaint_id = ?",
                new String[]{String.valueOf(complaintId)}
        );
    }

    // Assign complaint to staff or department

    public boolean assignComplaint(int complaintId, String assignedTo) {

        SQLiteDatabase db = this.getWritableDatabase();

        try {
            db.beginTransaction();

            // Get current complaint status
            android.database.Cursor cursor = db.rawQuery(
                    "SELECT status FROM Complaints WHERE complaint_id = ?",
                    new String[]{String.valueOf(complaintId)}
            );

            if (!cursor.moveToFirst()) {
                cursor.close();
                return false;
            }

            String oldStatus = cursor.getString(0);
            cursor.close();

            // Resolved complaints cannot be reassigned
            if ("Resolved".equals(oldStatus)) {
                return false;
            }

            // Update assigned staff or department
            android.content.ContentValues values =
                    new android.content.ContentValues();

            values.put("assigned_to", assignedTo);

            int rows = db.update(
                    TABLE_COMPLAINTS,
                    values,
                    "complaint_id = ?",
                    new String[]{String.valueOf(complaintId)}
            );

            if (rows == 0) {
                return false;
            }

            // Change status to Assigned if it has not
            // already progressed beyond that stage
            if (getStatusOrder(oldStatus) < getStatusOrder("Assigned")) {

                android.content.ContentValues statusValues =
                        new android.content.ContentValues();

                statusValues.put("status", "Assigned");

                db.update(
                        TABLE_COMPLAINTS,
                        statusValues,
                        "complaint_id = ?",
                        new String[]{String.valueOf(complaintId)}
                );

                String updatedAt = new java.text.SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss",
                        java.util.Locale.getDefault()
                ).format(new java.util.Date());

                android.content.ContentValues historyValues =
                        new android.content.ContentValues();

                historyValues.put("complaint_id", complaintId);
                historyValues.put("old_status", oldStatus);
                historyValues.put("new_status", "Assigned");
                historyValues.put("remarks", "Complaint assigned to " + assignedTo);
                historyValues.put("updated_at", updatedAt);
                long historyId = db.insert(TABLE_STATUS_HISTORY, null, historyValues);
                if (historyId == -1) {
                    return false;
                }
            }
            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.endTransaction();
        }
    }
    // Get the order of each complaint status
    private int getStatusOrder(String status) {
        switch (status) {
            case "Reported":
                return 1;
            case "Acknowledged":
                return 2;
            case "Assigned":
                return 3;
            case "In Progress":
                return 4;
            case "Resolved":
                return 5;
            default:
                return -1;
        }
    }
    // Update complaint status with transition validation
    public boolean updateComplaintStatus(
            int complaintId,
            String newStatus,
            String remarks) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = null;

        try {
            db.beginTransaction();

            // Get the current status
            cursor = db.rawQuery(
                    "SELECT status FROM Complaints WHERE complaint_id = ?",
                    new String[]{String.valueOf(complaintId)}
            );

            if (!cursor.moveToFirst()) {
                cursor.close();
                cursor = null;
                return false;
            }

            String oldStatus = cursor.getString(0);

            cursor.close();
            cursor = null;

            // Validate the requested status
            int oldOrder = getStatusOrder(oldStatus);
            int newOrder = getStatusOrder(newStatus);

            // Reject invalid status values
            if (oldOrder == -1 || newOrder == -1) {
                return false;
            }

            // Do not allow same status or backward movement
            if (newOrder <= oldOrder) {
                return false;
            }

            // Require remarks for every status update
            if (remarks == null || remarks.trim().isEmpty()) {
                return false;
            }

            // Get current date and time
            String updatedAt = new java.text.SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    java.util.Locale.getDefault()
            ).format(new java.util.Date());

            // Update complaint status
            ContentValues complaintValues = new ContentValues();

            complaintValues.put("status", newStatus);

            int rowsUpdated = db.update(
                    TABLE_COMPLAINTS,
                    complaintValues,
                    "complaint_id = ?",
                    new String[]{String.valueOf(complaintId)}
            );

            if (rowsUpdated == 0) {
                return false;
            }

            // Insert status history record
            ContentValues historyValues = new ContentValues();

            historyValues.put("complaint_id", complaintId);
            historyValues.put("old_status", oldStatus);
            historyValues.put("new_status", newStatus);
            historyValues.put("remarks", remarks.trim());
            historyValues.put("updated_at", updatedAt);

            long historyId = db.insert(
                    TABLE_STATUS_HISTORY,
                    null,
                    historyValues
            );
            if (historyId == -1) {
                return false;
            }
            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.endTransaction();
        }
    }

    // Get status history of a complaint
    public Cursor getStatusHistory(int complaintId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT old_status, new_status, remarks, updated_at " +
                        "FROM StatusHistory " +
                        "WHERE complaint_id = ? " +
                        "ORDER BY history_id DESC",
                new String[]{String.valueOf(complaintId)}
        );
    }

    public long submitComplaint(
            int userId,
            String title,
            String category,
            String description,
            String priority) {
        SQLiteDatabase db = this.getWritableDatabase();
        String currentTime = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());
        long complaintId = -1;
        db.beginTransaction();
        try {
            ContentValues complaintValues = new ContentValues();
            complaintValues.put("user_id", userId);
            complaintValues.put("title", title);
            complaintValues.put("category", category);
            complaintValues.put("description", description);
            complaintValues.put("priority", priority);
            complaintValues.put("status", "Reported");
            complaintValues.put("created_at", currentTime);
            complaintId = db.insertOrThrow(
                    "Complaints",
                    null,
                    complaintValues
            );

            ContentValues historyValues = new ContentValues();
            historyValues.put("complaint_id", complaintId);
            historyValues.putNull("old_status");
            historyValues.put("new_status", "Reported");
            historyValues.put("remarks", "Complaint submitted");
            historyValues.put("updated_at", currentTime);
            db.insertOrThrow("StatusHistory", null, historyValues
            );
            db.setTransactionSuccessful();
        } catch (SQLException e) {
            e.printStackTrace();
            complaintId = -1;
        } finally {
            db.endTransaction();
        }
        return complaintId;
    }
    public Cursor getStudentComplaints(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                "Complaints",
                new String[]{
                        "complaint_id",
                        "title",
                        "category",
                        "description",
                        "priority",
                        "status",
                        "created_at"
                },
                "user_id = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                "created_at DESC"
        );
    }
    public Cursor getStudentComplaintById(int complaintId, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                "Complaints",
                new String[]{
                        "complaint_id",
                        "title",
                        "category",
                        "description",
                        "priority",
                        "status",
                        "assigned_to",
                        "created_at"
                },
                "complaint_id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(complaintId),
                        String.valueOf(userId)
                },
                null,
                null,
                null
        );
    }
}
