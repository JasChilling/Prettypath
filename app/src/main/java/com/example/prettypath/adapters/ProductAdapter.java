package com.example.prettypath.adapters;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prettypath.R;
import com.example.prettypath.models.Product;

import java.util.List;

/**
 * Adapter for displaying products in the Home screen.
 * Supports different item layouts (Grid vs horizontal scroll).
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    /**
     * Listener interface to handle clicks on product items or their 'Add to Cart' buttons.
     */
    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onAddToCart(Product product);
    }

    private final List<Product> list;
    private final int layoutId;
    private final OnProductClickListener listener;

    public ProductAdapter(List<Product> list, int layoutId, OnProductClickListener listener) {
        this.list = list;
        this.layoutId = layoutId;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the specified layout for each product item
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = list.get(position);
        
        // Populate UI with product data
        holder.name.setText(product.getName());

        // Handle image loading (Resource vs Uri)
        if (product.getImageUri() != null) {
            holder.image.setImageURI(Uri.parse(product.getImageUri()));
        } else {
            holder.image.setImageResource(product.getImageResId());
        }

        // Handle pricing and sale badges
        double displayPrice = product.isOnSale() ? product.getSalePrice() : product.getPrice();
        holder.price.setText(holder.itemView.getContext().getString(R.string.price_format, displayPrice));

        if (product.isOnSale()) {
            holder.originalPrice.setVisibility(View.VISIBLE);
            holder.saleBadge.setVisibility(View.VISIBLE);
            holder.originalPrice.setText(holder.itemView.getContext().getString(R.string.price_format, product.getPrice()));
            holder.saleBadge.setText(holder.itemView.getContext().getString(R.string.sale_badge, product.getSalePercentage()));
        } else {
            holder.originalPrice.setVisibility(View.GONE);
            holder.saleBadge.setVisibility(View.GONE);
        }

        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onProductClick(product);
        });

        holder.addToCart.setOnClickListener(v -> {
            if (listener != null) listener.onAddToCart(product);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    /**
     * ViewHolder class for caching UI components of a product item.
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView name, price, originalPrice, saleBadge;
        final Button addToCart;

        ViewHolder(View view) {
            super(view);
            image = view.findViewById(R.id.productImage);
            name = view.findViewById(R.id.productName);
            price = view.findViewById(R.id.productPrice);
            originalPrice = view.findViewById(R.id.productOriginalPrice);
            saleBadge = view.findViewById(R.id.saleBadge);
            addToCart = view.findViewById(R.id.addToCartBtn);
        }
    }
}
