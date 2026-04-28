package com.example.prettypath.activities;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.prettypath.R;
import com.example.prettypath.database.DatabaseHelper;
import com.example.prettypath.models.Product;

/**
 * Product Details screen.
 * Shows detailed info about a selected product and allows adding it to the cart.
 */
public class ProductActivity extends AppCompatActivity {
    
    private DatabaseHelper db;
    private Product product;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product);

        db = new DatabaseHelper(this);
        
        // Retrieve product ID from intent
        long productId = getIntent().getLongExtra("product_id", -1);
        product = db.getProductById(productId);

        if (product == null) {
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupUI();
    }

    private void setupUI() {
        ImageView image = findViewById(R.id.detailImage);
        TextView name = findViewById(R.id.detailName);
        TextView price = findViewById(R.id.detailPrice);
        TextView originalPrice = findViewById(R.id.detailOriginalPrice);
        TextView category = findViewById(R.id.detailCategory);
        TextView saleBadge = findViewById(R.id.detailSaleBadge);
        ImageButton backBtn = findViewById(R.id.detailBackBtn);
        Button addBtn = findViewById(R.id.detailAddToCartBtn);

        // Populate details
        if (product.getImageUri() != null) {
            image.setImageURI(Uri.parse(product.getImageUri()));
        } else {
            image.setImageResource(product.getImageResId());
        }

        name.setText(product.getName());
        category.setText(product.getCategory().toUpperCase());

        double displayPrice = product.isOnSale() ? product.getSalePrice() : product.getPrice();
        price.setText(getString(R.string.price_format, displayPrice));

        if (product.isOnSale()) {
            originalPrice.setVisibility(View.VISIBLE);
            saleBadge.setVisibility(View.VISIBLE);
            originalPrice.setText(getString(R.string.price_format, product.getPrice()));
            saleBadge.setText(getString(R.string.sale_badge, product.getSalePercentage()));
        }

        backBtn.setOnClickListener(v -> finish());
        
        addBtn.setOnClickListener(v -> {
            db.addToCart(product.getId());
            Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
