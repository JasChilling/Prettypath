package com.example.prettypath.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prettypath.R;
import com.example.prettypath.adapters.CartAdapter;
import com.example.prettypath.database.DatabaseHelper;
import com.example.prettypath.models.CartItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Shopping Cart screen.
 * Lists all items intended for purchase and calculates the total cost.
 */
public class CartActivity extends AppCompatActivity {
    
    private DatabaseHelper db;
    private CartAdapter adapter;
    private final List<CartItem> cartItems = new ArrayList<>();
    private TextView totalPriceTxt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        db = new DatabaseHelper(this);
        
        RecyclerView recyclerView = findViewById(R.id.cartRecycler);
        totalPriceTxt = findViewById(R.id.totalPrice);
        ImageButton backBtn = findViewById(R.id.backBtn);
        Button checkoutBtn = findViewById(R.id.checkoutBtn);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(cartItems, new CartAdapter.OnCartChangeListener() {
            @Override
            public void onQuantityChanged(long productId, int newQty) {
                db.updateCartQuantity(productId, newQty);
                loadCart(); // Refresh list after change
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
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            db.clearCart();
            Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_LONG).show();
            finish();
        });

        loadCart();
    }

    /**
     * Loads cart data from the database and updates the UI.
     */
    private void loadCart() {
        cartItems.clear();
        cartItems.addAll(db.getCartItems());
        adapter.notifyDataSetChanged();
        updateTotal();
    }

    /**
     * Calculates and displays the final price of all items in the cart.
     */
    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            double price = item.getProduct().isOnSale() ? item.getProduct().getSalePrice() : item.getProduct().getPrice();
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
