
package com.example.smartcomplaint;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smartcomplaint.database.DatabaseHelper;

public class LoginActivity extends AppCompatActivity {

    TextView tvLoginTitle;
    EditText etEmail, etPassword;
    Button btnLogin, btnRegister;

    DatabaseHelper databaseHelper;
    String selectedRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tvLoginTitle = findViewById(R.id.tvLoginTitle);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        databaseHelper = new DatabaseHelper(this);
        if (selectedRole == null) {
            selectedRole = "Student";
        }
        String role = getIntent().getStringExtra("USER_ROLE");
        selectedRole = (role == null) ? "Student" : role;
        if (selectedRole.equals("Admin")) {
            databaseHelper.ensureDefaultAdmin();
        }
        tvLoginTitle.setText(selectedRole + " Login");

        // Only students can register
        if (selectedRole.equals("Admin")) {
            btnRegister.setVisibility(android.view.View.GONE);
        }

        btnLogin.setOnClickListener(v -> performLogin());

        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );
            startActivity(intent);
        });
    }

    private void performLogin() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Please enter email and password",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            return;
        }
        int result = databaseHelper.loginUser(
                email, password, selectedRole
        );
        if (result > 0) {
            Toast.makeText(this,
                    "Login successful! Welcome.",
                    Toast.LENGTH_SHORT).show();

            if (selectedRole.equals("Admin")) {

                Intent intent = new Intent(
                        LoginActivity.this,
                        AdminDashboardActivity.class
                );
                startActivity(intent);
                finish();
            } else {
                Intent intent = new Intent(
                        LoginActivity.this,
                        StudentDashboardActivity.class
                );

                intent.putExtra("USER_ID", result);
                // Retrieve the student's name from the database
                android.database.Cursor cursor =
                        databaseHelper.getReadableDatabase().query(
                                "Users",
                                new String[]{"name"},
                                "user_id = ?",
                                new String[]{String.valueOf(result)},
                                null,
                                null,
                                null
                        );
                if (cursor.moveToFirst()) {
                    String studentName = cursor.getString(cursor.getColumnIndexOrThrow("name")
                    );
                    intent.putExtra("USER_NAME", studentName);
                }
                cursor.close();
                startActivity(intent);
                finish();
            }
        }else if (result == -1 || result == -3) {
            if (selectedRole.equals("Student")) {
                showRegistrationPrompt();
            } else {
                Toast.makeText(this,
                        "Admin account not found. Contact the administrator.",
                        Toast.LENGTH_LONG).show();
            }

        } else if (result == -2) {

            Toast.makeText(this,
                    "Incorrect password. Please try again.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void showRegistrationPrompt() {

        new AlertDialog.Builder(this)
                .setTitle("Account Not Found")
                .setMessage(
                        "No student account exists with these details. " +
                                "Would you like to create a new account?"
                )
                .setPositiveButton("Create Account", (dialog, which) -> {

                    Intent intent = new Intent(
                            LoginActivity.this,
                            RegisterActivity.class
                    );
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", (dialog, which) -> {dialog.dismiss();
                })
                .show();
    }
}
