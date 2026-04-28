package com.example.prettypath.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prettypath.R;
import com.example.prettypath.adapters.ProductAdapter;
import com.example.prettypath.database.DatabaseHelper;
import com.example.prettypath.models.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * Main dashboard of the application.
 * Displays featured products, sales, and provides navigation to Cart and Admin tools.
 */
public class HomeActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextView cartBadge;
    private RecyclerView saleRecycler, productsRecycler;
    private ProductAdapter saleAdapter, featuredAdapter;

    private final List<Product> saleProducts = new ArrayList<>();
    private final List<Product> featuredProducts = new ArrayList<>();
    private String currentCategory = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = new DatabaseHelper(this);
        db.ensureSeededProducts(); // Initialize DB with sample data if empty

        // UI Initialization
        cartBadge = findViewById(R.id.cartBadge);
        saleRecycler = findViewById(R.id.saleRecycler);
        productsRecycler = findViewById(R.id.productsRecycler);

        setupRecyclerViews();
        setupActions();
        setupFilters();

        // Initial Data Load
        loadSaleProducts();
        loadFeaturedProducts("all");
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh UI state when returning from other activities
        updateCartBadge();
        loadFeaturedProducts(currentCategory);
        checkAdminAccess();
    }

    /**
     * Configures the horizontal and grid RecyclerViews.
     */
    private void setupRecyclerViews() {
        // Horizontal Sales List
        saleRecycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        saleRecycler.setNestedScrollingEnabled(false);
        saleAdapter = new ProductAdapter(saleProducts, R.layout.item_sale_product, new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) { handleProductClick(product); }
            @Override
            public void onAddToCart(Product product) { handleAddToCart(product); }
        });
        saleRecycler.setAdapter(saleAdapter);

        // Vertical/Grid Products List
        productsRecycler.setLayoutManager(new GridLayoutManager(this, 2));
        productsRecycler.setNestedScrollingEnabled(false);
        featuredAdapter = new ProductAdapter(featuredProducts, R.layout.item_store_product, new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) { handleProductClick(product); }
            @Override
            public void onAddToCart(Product product) { handleAddToCart(product); }
        });
        productsRecycler.setAdapter(featuredAdapter);
    }

    /**
     * Handles general UI actions like Cart, Shop Now, and Admin features.
     */
    private void setupActions() {
        Button cartBtn = findViewById(R.id.cartBtn);
        Button shopNowBtn = findViewById(R.id.shopNowBtn);
        Button logoutBtn = findViewById(R.id.logoutBtn);
        Button addProductBtn = findViewById(R.id.addProductBtn);
        Button manageUsersBtn = findViewById(R.id.manageUsersBtn);
        NestedScrollView scrollView = findViewById(R.id.homeScroll);

        cartBtn.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        
        addProductBtn.setOnClickListener(v -> startActivity(new Intent(this, AddProductActivity.class)));
        
        manageUsersBtn.setOnClickListener(v -> startActivity(new Intent(this, ManageUsersActivity.class)));

        shopNowBtn.setOnClickListener(v -> {
            View section = findViewById(R.id.productsSection);
            scrollView.smoothScrollTo(0, section.getTop());
        });

        logoutBtn.setOnClickListener(v -> {
            getSharedPreferences("prettypath_prefs", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    /**
     * Toggles visibility of admin controls based on user role.
     */
    private void checkAdminAccess() {
        SharedPreferences prefs = getSharedPreferences("prettypath_prefs", MODE_PRIVATE);
        String role = prefs.getString("user_role", "customer");
        View adminSection = findViewById(R.id.adminControls);
        if (adminSection != null) {
            adminSection.setVisibility("admin".equals(role) ? View.VISIBLE : View.GONE);
        }
    }

    private void setupFilters() {
        findViewById(R.id.filterAllBtn).setOnClickListener(v -> applyFilter("all"));
        findViewById(R.id.filterSkinBtn).setOnClickListener(v -> applyFilter("skincare"));
        findViewById(R.id.filterNailsBtn).setOnClickListener(v -> applyFilter("nails"));
        findViewById(R.id.filterDietsBtn).setOnClickListener(v -> applyFilter("diets"));
    }

    private void applyFilter(String category) {
        currentCategory = category;
        loadFeaturedProducts(category);
        // Highlight active button (logic can be expanded)
    }

    private void loadSaleProducts() {
        saleProducts.clear();
        saleProducts.addAll(db.getSaleProducts());
        saleAdapter.notifyDataSetChanged();
    }

    private void loadFeaturedProducts(String category) {
        featuredProducts.clear();
        featuredProducts.addAll(db.getFeaturedProducts(category));
        featuredAdapter.notifyDataSetChanged();
    }

    private void handleAddToCart(Product product) {
        db.addToCart(product.getId());
        updateCartBadge();
        Toast.makeText(this, product.getName() + " added to cart", Toast.LENGTH_SHORT).show();
    }

    private void handleProductClick(Product product) {
        Intent intent = new Intent(this, ProductActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
    }

    private void updateCartBadge() {
        int count = db.getCartItemCount();
        cartBadge.setText(String.valueOf(count));
        cartBadge.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
