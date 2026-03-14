package com.example.admintastytracks;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.admintastytracks.adapter.MenuItemAdapter;
import com.example.admintastytracks.databinding.ActivityAllItemBinding;
import com.example.admintastytracks.model.AllMenu;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class AllItemActivity extends AppCompatActivity {

    private DatabaseReference databaseReference;
    private FirebaseDatabase database;
    private ArrayList<AllMenu> menuItems = new ArrayList<>();
    private ActivityAllItemBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityAllItemBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase Database instance and reference
        database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference(); // This is correctly initialized now

        retrieveMenuItems();

        binding.backBtn.setOnClickListener(v -> finish());
    }

    private void retrieveMenuItems() {
        DatabaseReference foodRef = database.getReference().child("menu"); // Correctly use database reference

        foodRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                menuItems.clear();

                for (DataSnapshot foodSnapshot : snapshot.getChildren()) {
                    AllMenu menuItem = foodSnapshot.getValue(AllMenu.class);
                    if (menuItem != null) {
                        // Set the key manually if necessary
                        menuItem.setKey(foodSnapshot.getKey());
                        menuItems.add(menuItem);
                    }
                }
                setAdapter();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("DatabaseError", "Error: " + error.getMessage());
            }
        });
    }

    private void setAdapter() {
        MenuItemAdapter adapter = new MenuItemAdapter(this, menuItems, position -> {
            deleteMenuItems(position);
        });
        binding.menuRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.menuRecyclerView.setAdapter(adapter);
    }

    private void deleteMenuItems(int position) {
        AllMenu menuItemToDelete = menuItems.get(position);
        String menuItemKey = menuItemToDelete.getKey();

        if (menuItemKey != null) {
            DatabaseReference foodMenuReference = database.getReference().child("menu").child(menuItemKey);
            foodMenuReference.removeValue().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Log.d("DeleteItem", "Item successfully deleted from database");
                    menuItems.remove(position);
                    binding.menuRecyclerView.getAdapter().notifyItemRemoved(position);
                } else {
                    Log.e("DeleteItem", "Error deleting item: " + task.getException().getMessage());
                    Toast.makeText(this, "Item not deleted", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Log.e("DeleteItem", "Menu item key is null");
            Toast.makeText(this, "Item key is null", Toast.LENGTH_SHORT).show();
        }
    }
}
