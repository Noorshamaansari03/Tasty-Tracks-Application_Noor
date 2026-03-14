package com.example.admintastytracks;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.admintastytracks.databinding.ActivityMainBinding;
import com.example.admintastytracks.model.OrderDetails;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private FirebaseDatabase database;
    private FirebaseAuth auth;
    private DatabaseReference completedOrderReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase instances
        database = FirebaseDatabase.getInstance();
        auth = FirebaseAuth.getInstance();

        setupListeners();
        pendingOrders();
        completedOrders();  // Corrected the method name to plural for consistency

        wholeTimeEarning();  // Call method to calculate total earnings
    }

    // Method to calculate the whole-time earnings from completed orders
    private void wholeTimeEarning() {
        List<Integer> listOfTotalPay = new ArrayList<>();

        // Reference to completed orders in Firebase
        DatabaseReference completedOrderReference = database.getReference("CompletedOrder");

        // Add a single event listener for completed orders
        completedOrderReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                    // Get order details
                    OrderDetails completedOrder = orderSnapshot.getValue(OrderDetails.class);

                    if (completedOrder != null) {
                        // Convert totalPrice from String to Integer after removing "Rs"
                        String totalPrice = completedOrder.getTotalPrice().replace("Rs", "").trim();
                        try {
                            int price = Integer.parseInt(totalPrice);
                            listOfTotalPay.add(price);  // Add price to the list
                        } catch (NumberFormatException e) {
                            // Handle parsing errors if the total price is not a valid integer
                            e.printStackTrace();
                        }
                    }
                }
                // Calculate the sum of total earnings
                int totalEarnings = 0;
                for (int price : listOfTotalPay) {
                    totalEarnings += price;
                }

                // Display the total earnings
                binding.wholeTimeEarning.setText(totalEarnings + " Rs");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle any errors
                error.toException().printStackTrace();
            }
        });
    }

    // Method to fetch and display completed orders count
    private void completedOrders() {
        DatabaseReference completedOrderReference = database.getReference("CompletedOrder");

        // Add a single event listener for completed orders count
        completedOrderReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Fetch and set completed order count
                int completedOrderItemCount = (int) snapshot.getChildrenCount();
                binding.completedOrders.setText(String.valueOf(completedOrderItemCount));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle any errors
                error.toException().printStackTrace();
            }
        });
    }

    // Method to set up listeners for buttons
    private void setupListeners() {
        binding.addMenu.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddItemActivity.class)));
        binding.allItemMenu.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AllItemActivity.class)));
        binding.outForDeliveryButton.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, OutForDeliveryActivity.class)));
        binding.profile.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AdminProfile.class)));
        binding.createUser.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CreateUser.class)));
        binding.pendingOrder.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, PendingOrder.class)));

        binding.logoutButton.setOnClickListener(view -> {
            auth.signOut();
            Intent intent = new Intent(MainActivity.this, SignupActivity.class);
            startActivity(intent);
            finish();
        });
    }

    // Method to fetch and display pending orders count
    private void pendingOrders() {
        DatabaseReference pendingOrderReference = database.getReference("Order Details");

        // Add a single event listener for pending orders count
        pendingOrderReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Check if snapshot has data
                if (snapshot.exists()) {
                    // Fetch and set pending order count
                    int pendingOrderItemCount = (int) snapshot.getChildrenCount();
                    binding.pendingOrders.setText(String.valueOf(pendingOrderItemCount));
                } else {
                    // Log if no data exists at the path
                    Log.e("MainActivity", "No pending orders found.");
                    binding.pendingOrders.setText("0");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle any errors
                Log.e("MainActivity", "Error fetching pending orders: " + error.getMessage());
                error.toException().printStackTrace();
            }
        });
    }

}
