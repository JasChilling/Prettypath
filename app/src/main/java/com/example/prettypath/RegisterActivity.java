package com.example.prettypath;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {

	private FirebaseAuth auth;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_register);

		auth = FirebaseAuth.getInstance();

		EditText email = findViewById(R.id.email);
		EditText password = findViewById(R.id.password);
		Button registerBtn = findViewById(R.id.registerBtn);

		registerBtn.setOnClickListener(v -> auth.createUserWithEmailAndPassword(
				email.getText().toString(),
				password.getText().toString()
		).addOnCompleteListener(task -> {
			if (task.isSuccessful()) {
				Toast.makeText(RegisterActivity.this, "Account created", Toast.LENGTH_SHORT).show();
				finish();
			} else {
				Toast.makeText(RegisterActivity.this, "Error", Toast.LENGTH_SHORT).show();
			}
		}));
	}
}


