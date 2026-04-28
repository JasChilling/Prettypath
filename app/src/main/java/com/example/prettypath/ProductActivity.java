package com.example.prettypath;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ProductActivity extends AppCompatActivity {

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_product);

		RecyclerView recyclerView = findViewById(R.id.recyclerView);
		recyclerView.setLayoutManager(new LinearLayoutManager(this));

		DatabaseReference ref = FirebaseDatabase.getInstance().getReference("products");
		ref.addValueEventListener(new ValueEventListener() {
			@Override
			public void onDataChange(@NonNull DataSnapshot snapshot) {
				List<com.example.prettypath.Product> list = new ArrayList<>();

				for (DataSnapshot child : snapshot.getChildren()) {
					com.example.prettypath.Product product = child.getValue(com.example.prettypath.Product.class);
					if (product != null) {
						list.add(product);
					}
				}

				recyclerView.setAdapter(new com.example.prettypath.ProductAdapter(list));
			}

			@Override
			public void onCancelled(@NonNull DatabaseError error) {
				// No-op
			}
		});
	}
}



