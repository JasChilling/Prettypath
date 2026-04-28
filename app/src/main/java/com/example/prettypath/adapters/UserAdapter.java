package com.example.prettypath.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prettypath.R;
import com.example.prettypath.models.User;

import java.util.List;

/**
 * Adapter for the Admin User Management list.
 */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    public interface OnUserActionListener {
        void onDelete(User user);
        void onToggleRole(User user);
    }

    private final List<User> users;
    private final OnUserActionListener listener;

    public UserAdapter(List<User> users, OnUserActionListener listener) {
        this.users = users;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);
        holder.name.setText(user.getEmail());
        holder.role.setText(user.getRole().toUpperCase());

        holder.deleteBtn.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(user);
        });
        
        holder.promoteBtn.setOnClickListener(v -> {
            if (listener != null) listener.onToggleRole(user);
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView name, role;
        final ImageButton promoteBtn, deleteBtn;

        public ViewHolder(View v) {
            super(v);
            name = v.findViewById(R.id.userName);
            role = v.findViewById(R.id.userRole);
            promoteBtn = v.findViewById(R.id.promoteBtn);
            deleteBtn = v.findViewById(R.id.deleteUserBtn);
        }
    }
}
