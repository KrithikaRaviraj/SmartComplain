
package com.example.smartcomplaint.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.sqlite.SQLiteConstraintException;

import java.security.SecureRandom;
import java.security.spec.KeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import android.util.Base64;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "SmartComplaint.db";
    private static final int DATABASE_VERSION = 1;

    // Table names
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
        db.execSQL(
                "CREATE INDEX idx_complaints_user " +
                        "ON Complaints(user_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_complaints_status " +
                        "ON Complaints(status)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
    }

    // Register a new student
    public long registerStudent(String name, String usn,
                                String email, String password) {

        SQLiteDatabase db = this.getWritableDatabase();

        String passwordHash = hashPassword(password);

        if (passwordHash == null) {
            return -2; // Password hashing failed
        }

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("usn", usn);
        values.put("email", email);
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

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            String encodedSalt =
                    Base64.encodeToString(salt, Base64.NO_WRAP);

            String encodedHash =
                    Base64.encodeToString(hash, Base64.NO_WRAP);

            return iterations + ":" + encodedSalt + ":" + encodedHash;

        } catch (Exception e) {
            return null;
        }
    }

}
