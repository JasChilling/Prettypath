package com.example.prettypath.adapters;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prettypath.R;
import com.example.prettypath.models.CartItem;
import com.example.prettypath.models.Product;

import java.util.List;

/**
 * Adapter for the Shopping Cart list.
 * Handles quantity adjustments and item removal.
 */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface OnCartChangeListener {
        void onQuantityChanged(long productId, int newQty);
        void onRemoveItem(long productId);
    }

    private final List<CartItem> items;
    private final OnCartChangeListener listener;

    public CartAdapter(List<CartItem> items, OnCartChangeListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = items.get(position);
        Product p = item.getProduct();

        // Load image
        if (p.getImageUri() != null) {
            holder.image.setImageURI(Uri.parse(p.getImageUri()));
        } else {
            holder.image.setImageResource(p.getImageResId());
        }

        holder.name.setText(p.getName());
        double displayPrice = p.isOnSale() ? p.getSalePrice() : p.getPrice();
        holder.price.setText(holder.itemView.getContext().getString(R.string.price_format, displayPrice));
        holder.qty.setText(String.valueOf(item.getQuantity()));

        // Logic for quantity buttons
        holder.minusBtn.setOnClickListener(v -> {
            if (listener != null) listener.onQuantityChanged(p.getId(), item.getQuantity() - 1);
        });

        holder.plusBtn.setOnClickListener(v -> {
            if (listener != null) listener.onQuantityChanged(p.getId(), item.getQuantity() + 1);
        });

        holder.removeBtn.setOnClickListener(v -> {
            if (listener != null) listener.onRemoveItem(p.getId());
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView name, price, qty;
        final ImageButton minusBtn, plusBtn, removeBtn;

        public ViewHolder(View v) {
            super(v);
            image = v.findViewById(R.id.cartProductImage);
            name = v.findViewById(R.id.cartProductName);
            price = v.findViewById(R.id.cartProductPrice);
            qty = v.findViewById(R.id.cartProductQty);
            minusBtn = v.findViewById(R.id.minusBtn);
            plusBtn = v.findViewById(R.id.plusBtn);
            removeBtn = v.findViewById(R.id.removeBtn);
        }
    }
}
