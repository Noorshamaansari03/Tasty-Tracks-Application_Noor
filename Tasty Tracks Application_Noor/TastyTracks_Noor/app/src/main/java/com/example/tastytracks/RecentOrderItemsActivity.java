package com.example.tastytracks;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.tastytracks.adapter.RecentBuyAdapter;
import com.example.tastytracks.databinding.RecentorderitemsBinding;
import com.example.tastytracks.model.OrderDetails;

import java.util.ArrayList;

public class RecentOrderItemsActivity extends AppCompatActivity {

    private RecentorderitemsBinding binding;
    private ArrayList<String> allFoodNames;
    private ArrayList<String> allFoodImages;
    private ArrayList<String> allFoodPrices;
    private ArrayList<Integer> allFoodQuantities;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = RecentorderitemsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Intent intent = getIntent();
        ArrayList<OrderDetails> recentBuyOrderItem = (ArrayList<OrderDetails>) intent.getSerializableExtra("recentBuyOrderItem");
        if (recentBuyOrderItem != null && !recentBuyOrderItem.isEmpty()) {
            OrderDetails recentOrderDetails = recentBuyOrderItem.get(0);

            allFoodNames = new ArrayList<>(recentOrderDetails.getFoodItemName());
            allFoodImages = new ArrayList<>(recentOrderDetails.getFoodItemImage());
            allFoodPrices = new ArrayList<>(recentOrderDetails.getFoodItemPrice());
            allFoodQuantities = new ArrayList<>(recentOrderDetails.getFoodItemQuantities());
        }

        setAdapter();
    }

    private void setAdapter() {
        binding.rv.setLayoutManager(new LinearLayoutManager(this));
        RecentBuyAdapter adapter = new RecentBuyAdapter(
                this,
                allFoodNames,
                allFoodImages,
                allFoodPrices,
                allFoodQuantities
        );
        binding.rv.setAdapter(adapter);
    }
}
