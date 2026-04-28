package com.example.prettypath.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.prettypath.R;
import com.example.prettypath.database.DatabaseHelper;

/**
 * Handles new account creation.
 * All new accounts are created with the 'customer' role by default.
 */
public class RegisterActivity extends AppCompatActivity {

    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);

        EditText emailEdit = findViewById(R.id.email);
        EditText passwordEdit = findViewById(R.id.password);
        EditText confirmEdit = findViewById(R.id.confirmPassword);
        Button registerBtn = findViewById(R.id.registerBtn);

        registerBtn.setOnClickListener(v -> {
            String email = emailEdit.getText().toString().trim();
            String password = passwordEdit.getText().toString();
            String confirm = confirmEdit.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirm)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            if (db.userExists(email)) {
                Toast.makeText(this, "Email is already registered", Toast.LENGTH_SHORT).show();
                return;
            }

            if (db.createUser(email, password, "customer")) {
                Toast.makeText(this, "Account created! Please log in.", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
