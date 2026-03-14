package com.example.tastytracks;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tastytracks.databinding.ActivityPayOutBinding;
import com.example.tastytracks.model.OrderDetails;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class PayOutActivity extends AppCompatActivity {

    private ActivityPayOutBinding binding;
    private FirebaseAuth auth;
    private String userId;
    private DatabaseReference databaseReference;
    private String names;
    private String address;
    private String numbers;
    private String totalAmounts;
    private ArrayList<String> foodItemName;
    private ArrayList<String> foodItemPrice;
    private ArrayList<String> foodItemDescription;
    private ArrayList<String> foodItemImage;
    private ArrayList<String> foodItemIngredient;
    private ArrayList<Integer> foodItemQuantities;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityPayOutBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);

        auth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference();

        // Initialize ArrayLists
        foodItemName = new ArrayList<>();
        foodItemPrice = new ArrayList<>();
        foodItemImage = new ArrayList<>();
        foodItemDescription = new ArrayList<>();
        foodItemIngredient = new ArrayList<>();
        foodItemQuantities = new ArrayList<>();

        // Set user data
        setUserData();

        // Get data from the intent
        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra("FoodItemName")) {
                foodItemName = intent.getStringArrayListExtra("FoodItemName");
            }
            if (intent.hasExtra("FoodItemPrice")) {
                foodItemPrice = intent.getStringArrayListExtra("FoodItemPrice");
            }
            if (intent.hasExtra("FoodItemImage")) {
                foodItemImage = intent.getStringArrayListExtra("FoodItemImage");
            }
            if (intent.hasExtra("FoodItemDescription")) {
                foodItemDescription = intent.getStringArrayListExtra("FoodItemDescription");
            }
            if (intent.hasExtra("FoodItemIngredient")) {
                foodItemIngredient = intent.getStringArrayListExtra("FoodItemIngredient");
            }
            if (intent.hasExtra("FoodItemQuantities")) {
                foodItemQuantities = intent.getIntegerArrayListExtra("FoodItemQuantities");
            }
        }

        if (foodItemName == null || foodItemPrice == null || foodItemQuantities == null) {
            Toast.makeText(this, "Error loading item details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        totalAmounts = calculateTotalAmount() + "Rs";

        binding.totalAmount.setText(totalAmounts);

        binding.placeMyOrder.setOnClickListener(v -> {
            names = binding.name.getText().toString();
            address = binding.userAddress.getText().toString(); // Updated
            numbers = binding.phoneNo.getText().toString().trim();

            if (names.isEmpty() || address.isEmpty() || numbers.isEmpty()) {
                Toast.makeText(PayOutActivity.this, "Please enter all the details", Toast.LENGTH_SHORT).show();
            } else {
                placeOrder();
            }
        });

    }


    private void placeOrder() {
        userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
        long time = System.currentTimeMillis();
        String itemPushKey = databaseReference.child("Order Details").push().getKey();

        OrderDetails orderDetails = new OrderDetails(userId, names, foodItemName, foodItemImage, foodItemPrice,
                foodItemQuantities, address, numbers, time, itemPushKey, false, false, totalAmounts);

        DatabaseReference orderReference = databaseReference.child("Order Details").child(itemPushKey);
        orderReference.setValue(orderDetails).addOnSuccessListener(unused -> {
            congratsBottomSheet bottomSheetDialog = new congratsBottomSheet();
            bottomSheetDialog.show(getSupportFragmentManager(), "Test");
            removeItemFromCart();
            addItemToHistory(orderDetails);
        }).addOnFailureListener(e ->
                Toast.makeText(PayOutActivity.this, "Failed to order", Toast.LENGTH_SHORT).show()
        );
    }

    private void addItemToHistory(OrderDetails orderDetails) {
        databaseReference.child("Users").child(userId).child("Buy History")
                .child(orderDetails.getItemPushKey())
                .setValue(orderDetails);
    }

    private void removeItemFromCart() {
        DatabaseReference cartItemReference = databaseReference.child("Users").child(userId).child("Cart Items");
        cartItemReference.removeValue();
    }

    private int calculateTotalAmount() {
        int totalAmount = 0;
        if (foodItemPrice != null && foodItemQuantities != null &&
                foodItemPrice.size() == foodItemQuantities.size()) {
            for (int i = 0; i < foodItemPrice.size(); i++) {
                String price = foodItemPrice.get(i);
                int priceIntValue = price.replaceAll("[^\\d]", "").isEmpty() ? 0 : Integer.parseInt(price.replaceAll("[^\\d]", ""));
                int quantity = foodItemQuantities.get(i);
                totalAmount += priceIntValue * quantity;
            }
        } else {
            // Log or handle the case where the lists are not properly initialized or have mismatched sizes
            Toast.makeText(this, "Error calculating total amount", Toast.LENGTH_SHORT).show();
        }
        return totalAmount;
    }


    private void setUserData() {
        if (auth.getCurrentUser() != null) {
            String userid = auth.getCurrentUser().getUid();
            DatabaseReference userReference = databaseReference.child("Users").child(userid);

            userReference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String names = snapshot.child("name").getValue(String.class);
                        String addresses = snapshot.child("address").getValue(String.class);
                        String numbers = snapshot.child("number").getValue(String.class);

                        // Set text
                        binding.name.setText(names);
                        binding.userAddress.setText(addresses);  // Corrected here
                        binding.phoneNo.setText(numbers);
                    }
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    // Handle possible errors
                    Toast.makeText(PayOutActivity.this, "Failed to load user data", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}