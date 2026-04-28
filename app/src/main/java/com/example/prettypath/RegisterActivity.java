package com.example.prettypath;

import com.example.prettypath.DatabaseHelper;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

	private DatabaseHelper db;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_register);

		db = new DatabaseHelper(this);

		EditText email = findViewById(R.id.email);
		EditText password = findViewById(R.id.password);
		Button registerBtn = findViewById(R.id.registerBtn);

		registerBtn.setOnClickListener(v -> {
			String e = email.getText().toString().trim();
			String p = password.getText().toString();

			if (e.isEmpty() || p.isEmpty()) {
				Toast.makeText(RegisterActivity.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
				return;
			}

			if (db.userExists(e)) {
				Toast.makeText(RegisterActivity.this, "User already exists", Toast.LENGTH_SHORT).show();
				return;
			}

			boolean created = db.createUser(e, p);
			if (created) {
				Toast.makeText(RegisterActivity.this, "Account created", Toast.LENGTH_SHORT).show();
				// After registration go back to login screen
				finish();
			} else {
				Toast.makeText(RegisterActivity.this, "Error creating account", Toast.LENGTH_LONG).show();
			}
		});
	}
}


