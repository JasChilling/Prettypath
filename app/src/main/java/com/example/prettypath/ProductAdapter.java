package com.example.prettypath;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

	private final List<com.example.prettypath.Product> list;

	public ProductAdapter(List<com.example.prettypath.Product> list) {
		this.list = list;
	}

	public static class ViewHolder extends RecyclerView.ViewHolder {
		final TextView name;

		ViewHolder(View view) {
			super(view);
			name = view.findViewById(R.id.productName);
		}
	}

	@Override
	public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
		View view = LayoutInflater.from(parent.getContext())
				.inflate(R.layout.item_product, parent, false);
		return new ViewHolder(view);
	}

	@Override
	public int getItemCount() {
		return list.size();
	}

	@Override
	public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
		holder.name.setText(list.get(position).getName());
	}
}



