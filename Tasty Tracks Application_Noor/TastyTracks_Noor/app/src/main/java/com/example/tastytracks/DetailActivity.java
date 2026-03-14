package com.example.tastytracks;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.tastytracks.databinding.ActivityDetailBinding;
import com.example.tastytracks.model.CartItems;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class DetailActivity extends AppCompatActivity {

    private ActivityDetailBinding binding;
    private FirebaseAuth auth;
    private String foodImages;
    private String foodIngredients;
    private String foodDescription;
    private String foodPrices;
    private String foodNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inflate the layout and set the content view
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize FirebaseAuth instance
        auth = FirebaseAuth.getInstance();

        // Get data from Intent
        foodNames = getIntent().getStringExtra("MenuItemName");
        foodImages = getIntent().getStringExtra("MenuItemImage");
        foodPrices = getIntent().getStringExtra("MenuItemPrice");
        foodDescription = getIntent().getStringExtra("MenuItemDescription");
        foodIngredients = getIntent().getStringExtra("MenuItemIngredients");

        // Set data to views
        binding.ingriedientsTextView.setText(foodIngredients);
        binding.descriptionTextView.setText(foodDescription);
        Glide.with(this).load(Uri.parse(foodImages)).into(binding.detailFoodImage);
        binding.detailfoodName.setText(foodNames);

//         Set click listener for Add to Cart button
        binding.detailButton.setOnClickListener(v ->
                addItemToCart());

    }

    private void addItemToCart() {
        // Get Firebase database reference
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();
        String userUid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";

        // Create a CartItems object
        CartItems cartItem = new CartItems();
        cartItem.setFoodName(foodNames);
        cartItem.setFoodPrice(foodPrices);
        cartItem.setFoodDescription(foodDescription);
        cartItem.setFoodImage(foodImages);
        cartItem.setFoodQuantity(1);
        cartItem.setFoodIngredient(foodIngredients);

        // Save cart item to Firebase
        database.child("Users").child(userUid).child("Cart Items").push().setValue(cartItem)
                .addOnSuccessListener(eVoid -> Toast.makeText(DetailActivity.this, "Item added to cart successfully", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(DetailActivity.this, "Failed to add item to cart", Toast.LENGTH_SHORT).show());


        binding.backbtn.setOnClickListener(v -> {
            Log.d("DetailActivity", "Back button clicked!");
            finish();  // Finish current activity
        });


    }
}
