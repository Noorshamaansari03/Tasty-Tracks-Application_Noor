package com.example.admintastytracks;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.admintastytracks.adapter.OrderDetailsAdapter;
import com.example.admintastytracks.databinding.ActivityOrderDetailsBinding;
import com.example.admintastytracks.model.OrderDetails;

import java.util.ArrayList;
import java.util.List;

public class OrderDetailsActivity extends AppCompatActivity {

    private ActivityOrderDetailsBinding binding;
    private String userName = null;
    private String address = null;
    private String phoneNumber = null;
    private String totalPrice = null;

    // Initialize lists for food details
    private List<String> foodNames = new ArrayList<>();
    private List<String> foodImages = new ArrayList<>();
    private List<Integer> foodQuantities = new ArrayList<>();
    private List<Integer> foodPrices = new ArrayList<>();  // Changed to List<Integer>

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inflate the layout using ViewBinding
        binding = ActivityOrderDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set up the back button functionality
        binding.backButton.setOnClickListener(v -> finish());

        // Retrieve data from intent
        getDataFromIntent();
    }

    private void getDataFromIntent() {
        // Retrieve the OrderDetails object passed via Intent
        OrderDetails receivedOrderDetails = (OrderDetails) getIntent().getSerializableExtra("UserOrderDetails");

        if (receivedOrderDetails != null) {
            // Extract data from OrderDetails object
            userName = receivedOrderDetails.getUserName();
            foodNames = new ArrayList<>(receivedOrderDetails.getFoodItemName());
            foodImages = new ArrayList<>(receivedOrderDetails.getFoodItemImage());
            foodQuantities = new ArrayList<>(receivedOrderDetails.getFoodItemQuantities());
            address = receivedOrderDetails.getAddress();
            phoneNumber = receivedOrderDetails.getPhoneNumber();

            // Convert foodPrices from List<String> to List<Integer>
            for (String price : receivedOrderDetails.getFoodItemPrice()) {
                foodPrices.add(Integer.parseInt(price));  // Convert String to Integer
            }
            totalPrice = receivedOrderDetails.getTotalPrice();

            // Set user details and initialize the adapter
            setUserDetails();
            setAdapter();
        }
    }

    private void setAdapter() {
        // Set up the RecyclerView layout manager and adapter
        binding.orderDetailsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        OrderDetailsAdapter adapter = new OrderDetailsAdapter(this, foodNames, foodQuantities, foodImages, foodPrices);
        binding.orderDetailsRecyclerView.setAdapter(adapter);
    }

    private void setUserDetails() {
        // Set user details in the appropriate views
        binding.name.setText(userName);
        binding.userAddress.setText(address);
        binding.phoneNo.setText(phoneNumber);
        binding.totalPay.setText(totalPrice);
    }
}
