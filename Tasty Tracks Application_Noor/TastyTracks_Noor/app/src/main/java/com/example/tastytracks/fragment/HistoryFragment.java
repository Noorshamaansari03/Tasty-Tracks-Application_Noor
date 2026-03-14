package com.example.tastytracks.fragment;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tastytracks.RecentOrderItemsActivity;
import com.example.tastytracks.adapter.BuyAgainAdapter;
import com.example.tastytracks.databinding.FragmentHistoryBinding;
import com.example.tastytracks.model.OrderDetails;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoryFragment extends Fragment {

    private FragmentHistoryBinding binding;
    private FirebaseDatabase database;
    private FirebaseAuth auth;
    private String userId;
    private BuyAgainAdapter adapter;
    private List<OrderDetails> listOfOrderItem = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentHistoryBinding.inflate(inflater, container, false);

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance();

        // Initialize Firebase Database
        database = FirebaseDatabase.getInstance();

        // Retrieve and display the user order history
        retrieveBuyHistory();

        // Set up click listeners
        binding.recentBuyItem.setOnClickListener(v -> seeRecentBuyItem());
        binding.receivedButton.setOnClickListener(v -> updateOrderStatus());

        return binding.getRoot();
    }

    private void updateOrderStatus() {
        if (!listOfOrderItem.isEmpty()) {
            String itemPushKey = listOfOrderItem.get(0).getItemPushKey();
            DatabaseReference completeOrderReference = database.getReference("CompletedOrder").child(itemPushKey);
            completeOrderReference.child("paymentReceived").setValue(true);
        }
    }

    private void seeRecentBuyItem() {
        if (!listOfOrderItem.isEmpty()) {
            OrderDetails recentBuy = listOfOrderItem.get(0);
            Intent intent = new Intent(getContext(), RecentOrderItemsActivity.class);
            intent.putExtra("recentBuyOrderItem", new ArrayList<>(listOfOrderItem));
            startActivity(intent);
        }
    }

    private void retrieveBuyHistory() {
        binding.recentBuyItem.setVisibility(View.INVISIBLE);

        userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
        DatabaseReference buyItemReference = database.getReference("Users").child(userId).child("Buy History");
        buyItemReference.orderByChild("currentTime").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                listOfOrderItem.clear();
                for (DataSnapshot buySnapshot : snapshot.getChildren()) {
                    OrderDetails buyHistoryItem = buySnapshot.getValue(OrderDetails.class);
                    if (buyHistoryItem != null) {
                        listOfOrderItem.add(buyHistoryItem);
                    }
                }

                // Sort items in reverse to make the most recent item first
                Collections.reverse(listOfOrderItem);

                Log.d("HistoryFragment", "Number of orders retrieved: " + listOfOrderItem.size());

                if (!listOfOrderItem.isEmpty()) {
                    // Display the most recent order details
                    setDataInRecentBuyItem();
                    // Setup the recycler view with previous order details
                    setPreviousItemRecyclerView();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Handle possible errors
                Log.e("HistoryFragment", "Database error: " + error.getMessage());
            }
        });
    }

    private void setDataInRecentBuyItem() {
        binding.recentBuyItem.setVisibility(View.VISIBLE);

        OrderDetails recentOrderItem = !listOfOrderItem.isEmpty() ? listOfOrderItem.get(0) : null;
        if (recentOrderItem != null) {
            binding.buyAgainFood.setText(recentOrderItem.getFoodItemName() != null ? recentOrderItem.getFoodItemName().get(0) : "");
            binding.buyAgainPrice.setText(recentOrderItem.getFoodItemPrice() != null ? recentOrderItem.getFoodItemPrice().get(0) : "");
            String image = recentOrderItem.getFoodItemImage() != null ? recentOrderItem.getFoodItemImage().get(0) : "";
            Uri uri = Uri.parse(image);

            Glide.with(requireContext()).load(uri).into(binding.buyAgainImage);

            boolean isOrderAccepted = recentOrderItem.isOrderAccepted();
            if (isOrderAccepted) {
                binding.orderStatus.getBackground().setTint(Color.GREEN);
                binding.receivedButton.setVisibility(View.VISIBLE);
            }

            Log.d("RecentOrder", "Recent order name: " + recentOrderItem.getFoodItemName());
        }
    }

    private void setPreviousItemRecyclerView() {
        List<String> names = new ArrayList<>();
        List<String> prices = new ArrayList<>();
        List<String> images = new ArrayList<>();
        for (int i = 1; i < listOfOrderItem.size(); i++) {
            OrderDetails item = listOfOrderItem.get(i);
            if (item.getFoodItemName() != null && item.getFoodItemPrice() != null && item.getFoodItemImage() != null) {
                names.add(item.getFoodItemName().get(0));
                prices.add(item.getFoodItemPrice().get(0));
                images.add(item.getFoodItemImage().get(0));
            }
        }
        RecyclerView recyclerView = binding.buyAgainRecyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BuyAgainAdapter(names, prices, images, requireContext());
        recyclerView.setAdapter(adapter);
    }

    public List<OrderDetails> getListOfOrderItems() {
        return listOfOrderItem;
    }
}
