package com.example.admintastytracks;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.admintastytracks.adapter.DeliveryAdapter;
import com.example.admintastytracks.databinding.ActivityOutForDeliveryBinding;
import com.example.admintastytracks.model.OrderDetails;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;

import java.util.ArrayList;

public class OutForDeliveryActivity extends AppCompatActivity {

    private ActivityOutForDeliveryBinding binding;
    private FirebaseDatabase database;
    private ArrayList<OrderDetails> listOfCompleteOrderList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityOutForDeliveryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase and list
        database = FirebaseDatabase.getInstance();
        listOfCompleteOrderList = new ArrayList<>();

        // Set up back button to finish the activity
        binding.backBtn.setOnClickListener(v -> finish());

        // Retrieve order details and set up the RecyclerView
        retrieveCompleteOrderDetails();
    }

    private void retrieveCompleteOrderDetails() {
        // Use Query instead of DatabaseReference to order the data by "currentTime"
        Query completeOrderReference = database.getReference("CompletedOrder").orderByChild("currentTime");

        completeOrderReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // Clear the list before populating it with new data
                listOfCompleteOrderList.clear();

                // Retrieve and add orders to the list
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    OrderDetails order = snapshot.getValue(OrderDetails.class);
                    if (order != null) {
                        listOfCompleteOrderList.add(order);
                    }
                }

                // Reverse the list to display the latest orders first
                java.util.Collections.reverse(listOfCompleteOrderList);

                // Set the data into RecyclerView
                setDataIntoRecyclerView();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle any errors
            }
        });
    }

    private void setDataIntoRecyclerView() {
        // Initialize lists to hold customer names and payment status
        ArrayList<String> customerName = new ArrayList<>();
        ArrayList<Boolean> moneyStatus = new ArrayList<>();

        for (OrderDetails order : listOfCompleteOrderList) {
            if (order.getUserName() != null) {
                customerName.add(order.getUserName());
            }
            moneyStatus.add(order.isPaymentReceived());
        }

        // Initialize the adapter with the customer names and payment status
        DeliveryAdapter adapter = new DeliveryAdapter(customerName, moneyStatus);
        binding.deliveryRecyclerView.setAdapter(adapter);
        binding.deliveryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    }
}
