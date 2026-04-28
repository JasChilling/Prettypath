package com.example.prettypath.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.prettypath.R;
import com.example.prettypath.database.DatabaseHelper;

/**
 * Admin Activity for adding new products to the catalog.
 * Supports selecting an image from the gallery.
 */
public class AddProductActivity extends AppCompatActivity {

    private ImageView selectedImage;
    private EditText editName, editPrice;
    private Spinner categorySpinner;
    private DatabaseHelper db;
    private Uri imageUri;

    // Launcher for picking an image from the device storage
    private final ActivityResultLauncher<String> mGetContent = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    imageUri = uri;
                    selectedImage.setImageURI(uri);
                    // Persist permissions so we can load the image later
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        db = new DatabaseHelper(this);

        selectedImage = findViewById(R.id.selectedImage);
        editName = findViewById(R.id.editProductName);
        editPrice = findViewById(R.id.editProductPrice);
        categorySpinner = findViewById(R.id.categorySpinner);
        Button selectImageBtn = findViewById(R.id.selectImageBtn);
        Button saveBtn = findViewById(R.id.saveProductBtn);

        // Populate category dropdown
        String[] categories = {"skincare", "nails", "diets"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        selectImageBtn.setOnClickListener(v -> mGetContent.launch("image/*"));

        saveBtn.setOnClickListener(v -> {
            String name = editName.getText().toString().trim();
            String priceStr = editPrice.getText().toString().trim();
            String category = categorySpinner.getSelectedItem().toString();

            if (name.isEmpty() || priceStr.isEmpty() || imageUri == null) {
                Toast.makeText(this, "Please fill all fields and pick an image", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double price = Double.parseDouble(priceStr);
                if (db.addProduct(name, category, price, imageUri.toString()) != -1) {
                    Toast.makeText(this, "Product added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Database error", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid price format", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
