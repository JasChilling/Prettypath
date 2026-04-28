package com.example.prettypath;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ManageUsersActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private UserAdapter adapter;
    private List<User> userList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        db = new DatabaseHelper(this);
        RecyclerView recyclerView = findViewById(R.id.usersRecycler);
        ImageButton backBtn = findViewById(R.id.usersBackBtn);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UserAdapter(userList, new UserAdapter.OnUserActionListener() {
            @Override
            public void onDelete(User user) {
                if (user.getEmail().equals("admin@prettypath.com")) {
                    Toast.makeText(ManageUsersActivity.this, "Cannot delete primary admin", Toast.LENGTH_SHORT).show();
                    return;
                }
                db.deleteUser(user.getId());
                loadUsers();
            }

            @Override
            public void onToggleRole(User user) {
                if (user.getEmail().equals("admin@prettypath.com")) {
                    Toast.makeText(ManageUsersActivity.this, "Cannot change primary admin role", Toast.LENGTH_SHORT).show();
                    return;
                }
                String newRole = user.getRole().equals("admin") ? "customer" : "admin";
                db.updateUserRole(user.getId(), newRole);
                loadUsers();
            }
        });
        recyclerView.setAdapter(adapter);

        backBtn.setOnClickListener(v -> finish());
        loadUsers();
    }

    private void loadUsers() {
        userList.clear();
        userList.addAll(db.getAllUsers());
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
