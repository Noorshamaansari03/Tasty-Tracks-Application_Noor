package com.example.admintastytracks;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.admintastytracks.OrderDetailsActivity;
import com.example.admintastytracks.adapter.PendingOrderAdapter;
import com.example.admintastytracks.databinding.ActivityPendingOrderBinding;
import com.example.admintastytracks.model.OrderDetails;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class PendingOrder extends AppCompatActivity implements PendingOrderAdapter.onItemClicked {

    private ActivityPendingOrderBinding binding;
    private List<String> listOfName = new ArrayList<>();
    private List<String> listOfTotalPrice = new ArrayList<>();
    private List<String> listOfImageFirstFoodOrder = new ArrayList<>();
    private List<OrderDetails> listOfOrderItem = new ArrayList<>();
    private FirebaseDatabase database;
    private DatabaseReference databaseOrderDetails;
    private PendingOrderAdapter adapter; // Declare the adapter as a class-level variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPendingOrderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase
        database = FirebaseDatabase.getInstance();
        databaseOrderDetails = database.getReference("Order Details");

        // Initialize RecyclerView and set the adapter
        initRecyclerView();

        // Retrieve order details
        getOrderDetails();

        // Set up back button click listener
        binding.backBtn.setOnClickListener(v -> finish());
    }

    private void initRecyclerView() {
        // Set up the RecyclerView layout manager and empty adapter initially
        binding.pendingOrderRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PendingOrderAdapter(listOfName, listOfTotalPrice, listOfImageFirstFoodOrder, this, this);
        binding.pendingOrderRecyclerView.setAdapter(adapter);
    }

    private void getOrderDetails() {
        databaseOrderDetails.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listOfOrderItem.clear();
                for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                    OrderDetails orderDetails = orderSnapshot.getValue(OrderDetails.class);
                    if (orderDetails != null) {
                        listOfOrderItem.add(orderDetails);
                        Log.d("PendingOrder", "Order: " + orderDetails.getUserName()); // Log to verify data
                    }
                }

                // Handle no orders found
                if (listOfOrderItem.isEmpty()) {
                    Log.d("PendingOrder", "No orders found.");
                    binding.noPendingOrdersTextView.setVisibility(View.VISIBLE); // Show "No Pending Orders" message
                } else {
                    binding.noPendingOrdersTextView.setVisibility(View.GONE); // Hide the "No Pending Orders" message
                    addDataToListForRecyclerView(); // Only update the list if there are items
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("PendingOrder", "Database error: " + error.getMessage()); // Log any errors
                Toast.makeText(PendingOrder.this, "Error loading data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addDataToListForRecyclerView() {
        listOfName.clear();
        listOfTotalPrice.clear();
        listOfImageFirstFoodOrder.clear();

        for (OrderDetails orderItem : listOfOrderItem) {
            // Handle null or empty username
            listOfName.add(orderItem.getUserName() != null ? orderItem.getUserName() : "Unknown");

            // Handle null or empty price
            listOfTotalPrice.add(orderItem.getTotalPrice() != null ? orderItem.getTotalPrice() : "0");

            // Handle food item images safely
            if (orderItem.getFoodItemImage() != null && !orderItem.getFoodItemImage().isEmpty()) {
                listOfImageFirstFoodOrder.add(orderItem.getFoodItemImage().get(0)); // Adding only the first image
            } else {
                listOfImageFirstFoodOrder.add(""); // Placeholder for missing image
            }
        }

        Log.d("PendingOrder", "Names: " + listOfName.toString());
        Log.d("PendingOrder", "Prices: " + listOfTotalPrice.toString());
        Log.d("PendingOrder", "Images: " + listOfImageFirstFoodOrder.toString());
        adapter.notifyDataSetChanged(); // Notify adapter about data changes
    }

    // Corrected onItemClickListener method in Java
    @Override
    public void onItemClickListener(int position) {
        // Create an intent to navigate to OrderDetailsActivity
        Intent intent = new Intent(this, OrderDetailsActivity.class);
        OrderDetails selectedOrder = listOfOrderItem.get(position); // Get the selected order details

        // Pass the selected order details to the next activity
        intent.putExtra("UserOrderDetails", selectedOrder);
        startActivity(intent);
    }

    @Override
    public void onItemAcceptClickListener(int position) {
        // Get the push key of the item
        String childItemPushKey = listOfOrderItem.get(position).getItemPushKey();

        // Get reference for the selected order
        if (childItemPushKey != null) {
            DatabaseReference clickItemOrderReference = database.getReference().child("Order Details").child(childItemPushKey);
            clickItemOrderReference.child("orderAccepted").setValue(true);
            updateOrderAcceptStatus(position);  // Correct method name from upadte to update
        }
    }

    @Override
    public void onItemDispatchClickListener(int position) {
        // Get the push key of the item
        String dispatchItemPushKey = listOfOrderItem.get(position).getItemPushKey();

        if (dispatchItemPushKey != null) {
            DatabaseReference dispatchItemOrderReference = database.getReference().child("CompletedOrder").child(dispatchItemPushKey);

            // Move item to "CompletedOrder"
            dispatchItemOrderReference.setValue(listOfOrderItem.get(position))
                    .addOnSuccessListener(aVoid -> {
                        // After successful move, delete item from "OrderDetails"
                        deleteThisItemFromOrderDetails(dispatchItemPushKey);
                    });
        }
    }

    private void deleteThisItemFromOrderDetails(String dispatchItemPushKey) {
        DatabaseReference orderDetailsItemReference = database.getReference().child("Order Details").child(dispatchItemPushKey);

        orderDetailsItemReference.removeValue()
                .addOnSuccessListener(aVoid -> {
                    // Notify user about the successful dispatch
                    Toast.makeText(PendingOrder.this, "Order is Dispatched", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    // Notify user about the failed dispatch
                    Toast.makeText(PendingOrder.this, "Order is not Dispatched", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateOrderAcceptStatus(int position) {
        // Get the user ID and push key of the clicked item
        String userIdOfClickedItem = listOfOrderItem.get(position).getUserId();
        String pushKeyOfClickedItem = listOfOrderItem.get(position).getItemPushKey();

        if (userIdOfClickedItem != null && pushKeyOfClickedItem != null) {
            // Update the order status in user's BuyHistory
            DatabaseReference buyHistoryReference = database.getReference().child("Users").child(userIdOfClickedItem).child("Buy History").child(pushKeyOfClickedItem);
            buyHistoryReference.child("orderAccepted").setValue(true);

            // Update the order status in "OrderDetails"
            databaseOrderDetails.child(pushKeyOfClickedItem).child("orderAccepted").setValue(true);
        }
    }
}