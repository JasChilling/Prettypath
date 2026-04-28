package com.example.prettypath;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private List<CartItem> cartItems = new ArrayList<>();
    private TextView totalPriceTxt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.cartRecycler);
        totalPriceTxt = findViewById(R.id.totalPrice);
        ImageButton backBtn = findViewById(R.id.backBtn);
        Button checkoutBtn = findViewById(R.id.checkoutBtn);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(cartItems, new CartAdapter.OnCartChangeListener() {
            @Override
            public void onQuantityChanged(long productId, int newQty) {
                db.updateCartQuantity(productId, newQty);
                loadCart();
            }

            @Override
            public void onRemoveItem(long productId) {
                db.removeFromCart(productId);
                loadCart();
            }
        });
        recyclerView.setAdapter(adapter);

        backBtn.setOnClickListener(v -> finish());
        checkoutBtn.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            db.clearCart();
            Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_LONG).show();
            finish();
        });

        loadCart();
    }

    private void loadCart() {
        cartItems.clear();
        cartItems.addAll(db.getCartItems());
        adapter.notifyDataSetChanged();
        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            Product p = item.getProduct();
            double price = p.isOnSale() ? p.getSalePrice() : p.getPrice();
            total += price * item.getQuantity();
        }
        totalPriceTxt.setText(getString(R.string.price_format, total));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
