package com.example.smartcomplaint;
import com.example.smartcomplaint.database.DatabaseHelper;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
public class MainActivity extends AppCompatActivity {

    Button btnStudent, btnAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        DatabaseHelper databaseHelper = new DatabaseHelper(this);
        databaseHelper.getWritableDatabase();
        btnStudent = findViewById(R.id.btnStudent);
        btnAdmin = findViewById(R.id.btnAdmin);


        btnStudent.setOnClickListener(v -> {
            android.content.Intent intent =
                    new android.content.Intent(MainActivity.this, LoginActivity.class);

            intent.putExtra("USER_ROLE", "Student");
            startActivity(intent);
        });

        btnAdmin.setOnClickListener(v -> {
            android.content.Intent intent =
                    new android.content.Intent(MainActivity.this, LoginActivity.class);

            intent.putExtra("USER_ROLE", "Admin");
            startActivity(intent);
        });
    }}
