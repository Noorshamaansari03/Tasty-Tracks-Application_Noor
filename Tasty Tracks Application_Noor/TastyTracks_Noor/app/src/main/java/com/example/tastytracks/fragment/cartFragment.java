package com.example.tastytracks.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.tastytracks.PayOutActivity;
import com.example.tastytracks.adapter.CartAdapter;
import com.example.tastytracks.databinding.FragmentCartBinding;
import com.example.tastytracks.model.CartItems;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class cartFragment extends Fragment {

    private FragmentCartBinding binding;
    private CartAdapter cartAdapter;
    private String userId;
    private FirebaseAuth auth;
    private FirebaseDatabase database;

    private List<String> foodNames;
    private List<String> foodPrices;
    private List<String> foodDescriptions;
    private List<String> foodImageUri;
    private List<Integer> quantities;
    private List<String> foodIngredient;

    public cartFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        retrieveCartItems();

        binding.proceedButton.setOnClickListener(view1 -> {
            // Ensure that order item details are fetched before starting PayOutActivity
            getOrderItemDetails();
        });

        return view;
    }

    private void getOrderItemDetails() {
        DatabaseReference orderItReference = database.getReference().child("Users").child(userId).child("Cart Items");

        List<String> foodName = new ArrayList<>();
        List<String> foodPrice = new ArrayList<>();
        List<String> foodDescription = new ArrayList<>();
        List<String> foodImage = new ArrayList<>();
        List<String> foodIngredient = new ArrayList<>();

        // Get item quantities
        List<Integer> foodQuantities = cartAdapter.getUpdatedItemQuantities();

        orderItReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot foodSnapshot : snapshot.getChildren()) {
                    CartItems orderItems = foodSnapshot.getValue(CartItems.class);

                    if (orderItems != null) {
                        if (orderItems.getFoodName() != null) foodName.add(orderItems.getFoodName());
                        if (orderItems.getFoodPrice() != null) foodPrice.add(orderItems.getFoodPrice());
                        if (orderItems.getFoodDescription() != null) foodDescription.add(orderItems.getFoodDescription());
                        if (orderItems.getFoodImage() != null) foodImage.add(orderItems.getFoodImage());
                        if (orderItems.getFoodIngredient() != null) foodIngredient.add(orderItems.getFoodIngredient());
                    }
                }

                orderNow(foodName, foodPrice, foodDescription, foodImage, foodIngredient, foodQuantities);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Order making failed. Please try again", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void orderNow(
            List<String> foodName,
            List<String> foodPrice,
            List<String> foodDescription,
            List<String> foodImage,
            List<String> foodIngredient,
            List<Integer> foodQuantities
    ) {
        if (isAdded() && getContext() != null) {
            Intent intent = new Intent(requireContext(), PayOutActivity.class);
            intent.putStringArrayListExtra("FoodItemName", new ArrayList<>(foodName));
            intent.putStringArrayListExtra("FoodItemPrice", new ArrayList<>(foodPrice));
            intent.putStringArrayListExtra("FoodItemDescription", new ArrayList<>(foodDescription));
            intent.putStringArrayListExtra("FoodItemImage", new ArrayList<>(foodImage));
            intent.putStringArrayListExtra("FoodItemIngredient", new ArrayList<>(foodIngredient));
            intent.putIntegerArrayListExtra("FoodItemQuantities", new ArrayList<>(foodQuantities));
            startActivity(intent);
        }
    }

    private void retrieveCartItems() {
        database = FirebaseDatabase.getInstance();
        userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
        DatabaseReference foodReference = database.getReference().child("Users").child(userId).child("Cart Items");

        foodNames = new ArrayList<>();
        foodPrices = new ArrayList<>();
        foodDescriptions = new ArrayList<>();
        foodImageUri = new ArrayList<>();
        foodIngredient = new ArrayList<>();
        quantities = new ArrayList<>();

        foodReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot foodSnapshot : snapshot.getChildren()) {
                    CartItems cartItems = foodSnapshot.getValue(CartItems.class);

                    if (cartItems != null) {
                        if (cartItems.getFoodName() != null) foodNames.add(cartItems.getFoodName());
                        if (cartItems.getFoodPrice() != null) foodPrices.add(cartItems.getFoodPrice());
                        if (cartItems.getFoodDescription() != null) foodDescriptions.add(cartItems.getFoodDescription());
                        if (cartItems.getFoodImage() != null) foodImageUri.add(cartItems.getFoodImage());
                        if (cartItems.getFoodQuantity() != null) quantities.add(cartItems.getFoodQuantity());
                        if (cartItems.getFoodIngredient() != null) foodIngredient.add(cartItems.getFoodIngredient());
                    }
                }
                setAdapter();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Data not fetched", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setAdapter() {
        cartAdapter = new CartAdapter(requireContext(), foodNames, foodPrices, foodImageUri, foodDescriptions, quantities, foodIngredient);
        binding.cartrecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.cartrecyclerView.setAdapter(cartAdapter);
    }
}
