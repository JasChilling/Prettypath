package com.example.prettypath;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class HomeActivity extends AppCompatActivity {

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_home);

		Button productsBtn = findViewById(R.id.productsBtn);
		Button logoutBtn = findViewById(R.id.logoutBtn);
		Button loginBtn = findViewById(R.id.loginBtn);

		productsBtn.setOnClickListener(v ->
				startActivity(new Intent(HomeActivity.this, com.example.prettypath.ProductActivity.class)));

		logoutBtn.setOnClickListener(v -> {
			FirebaseAuth.getInstance().signOut();
			startActivity(new Intent(HomeActivity.this, com.example.prettypath.LoginActivity.class));
			finish();
		});

		loginBtn.setOnClickListener(v ->
				startActivity(new Intent(HomeActivity.this, com.example.prettypath.LoginActivity.class)));
	}
}


