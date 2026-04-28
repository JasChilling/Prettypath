package com.example.prettypath.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.prettypath.R;
import com.example.prettypath.database.DatabaseHelper;

/**
 * Entry point for existing users.
 * Validates credentials and manages session state.
 */
public class LoginActivity extends AppCompatActivity {

    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);

        // Auto-login if session exists
        SharedPreferences prefs = getSharedPreferences("prettypath_prefs", MODE_PRIVATE);
        if (prefs.getString("user_email", null) != null) {
            navigateToHome();
            return;
        }

        EditText emailEdit = findViewById(R.id.email);
        EditText passwordEdit = findViewById(R.id.password);
        Button loginBtn = findViewById(R.id.loginBtn);
        Button registerBtn = findViewById(R.id.registerBtn);

        loginBtn.setOnClickListener(v -> {
            String email = emailEdit.getText().toString().trim();
            String password = passwordEdit.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all details", Toast.LENGTH_SHORT).show();
                return;
            }

            if (db.validateUser(email, password)) {
                String role = db.getUserRole(email);
                prefs.edit()
                        .putString("user_email", email)
                        .putString("user_role", role)
                        .apply();
                navigateToHome();
            } else {
                Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
            }
        });

        registerBtn.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void navigateToHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
