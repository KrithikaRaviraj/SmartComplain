
package com.example.smartcomplaint;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.example.smartcomplaint.database.DatabaseHelper;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {
    DatabaseHelper databaseHelper;
    EditText etName, etUSN, etEmail;
    EditText etPassword, etConfirmPassword;
    Button btnCreateAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        databaseHelper = new DatabaseHelper(this);
        etName = findViewById(R.id.etName);
        etUSN = findViewById(R.id.etUSN);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);

        btnCreateAccount.setOnClickListener(v -> {

            String name = etName.getText().toString().trim();
            String usn = etUSN.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            String confirmPassword = etConfirmPassword.getText().toString();

            if (name.isEmpty() || usn.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {

                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Enter a valid email");
                return;
            }
            if (password.length() < 6) {etPassword.setError(
                        "Password must contain at least 6 characters");
                return;
            }
            if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Passwords do not match");
                return;
            }

            long result = databaseHelper.registerStudent(
                    name, usn, email, password
            );
            if (result > 0) {
                Toast.makeText(this,
                        "Account created successfully!",
                        Toast.LENGTH_LONG).show();
                finish(); // Return to the login screen
            } else if (result == -1) {
                Toast.makeText(this,
                        "Email or USN already registered!",
                        Toast.LENGTH_LONG).show();

            } else {
                Toast.makeText(this,
                        "Registration failed. Please try again.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
