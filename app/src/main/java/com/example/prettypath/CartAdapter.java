package com.example.prettypath;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface OnCartChangeListener {
        void onQuantityChanged(long productId, int newQty);
        void onRemoveItem(long productId);
    }

    private List<CartItem> items;
    private OnCartChangeListener listener;

    public CartAdapter(List<CartItem> items, OnCartChangeListener listener) {
        this.items = items;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, price, qty;
        ImageButton minusBtn, plusBtn, removeBtn;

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

        holder.image.setImageResource(p.getImageResId());
        holder.name.setText(p.getName());
        double displayPrice = p.isOnSale() ? p.getSalePrice() : p.getPrice();
        holder.price.setText(holder.itemView.getContext().getString(R.string.price_format, displayPrice));
        holder.qty.setText(String.valueOf(item.getQuantity()));

        holder.minusBtn.setOnClickListener(v -> listener.onQuantityChanged(p.getId(), item.getQuantity() - 1));
        holder.plusBtn.setOnClickListener(v -> listener.onQuantityChanged(p.getId(), item.getQuantity() + 1));
        holder.removeBtn.setOnClickListener(v -> listener.onRemoveItem(p.getId()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
