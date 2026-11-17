
package com.example.smartcomplaint;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    TextView tvLoginTitle;
    Button btnLogin, btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tvLoginTitle = findViewById(R.id.tvLoginTitle);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        String role = getIntent().getStringExtra("USER_ROLE");

        if (role == null) {
            role = "Student";
        }

        tvLoginTitle.setText(role + " Login");

        if (role.equals("Admin")) {
            btnRegister.setVisibility(android.view.View.GONE);
        }

        btnLogin.setOnClickListener(v -> {
            // Authentication will be implemented using SQLite.
        });

        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );
            startActivity(intent);
        });
    }
}
