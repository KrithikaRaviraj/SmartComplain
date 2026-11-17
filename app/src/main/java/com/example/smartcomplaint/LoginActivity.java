
package com.example.smartcomplaint;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    TextView tvLoginTitle;
    Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tvLoginTitle = findViewById(R.id.tvLoginTitle);
        btnLogin = findViewById(R.id.btnLogin);

        String role = getIntent().getStringExtra("USER_ROLE");

        if (role == null) {
            role = "Student";
        }

        tvLoginTitle.setText(role + " Login");

        btnLogin.setOnClickListener(v ->
                Toast.makeText(this,
                        "Login functionality will be added later!",
                        Toast.LENGTH_SHORT).show()
        );
    }
}
