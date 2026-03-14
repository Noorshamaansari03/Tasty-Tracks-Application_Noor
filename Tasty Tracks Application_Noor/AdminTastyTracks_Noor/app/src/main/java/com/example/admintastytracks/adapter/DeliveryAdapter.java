package com.example.admintastytracks.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.admintastytracks.databinding.DeliveryItemBinding;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DeliveryAdapter extends RecyclerView.Adapter<DeliveryAdapter.DeliveryViewHolder> {

    private final ArrayList<String> customerNames;
    private final ArrayList<Boolean> moneyStatus;

    // Constructor with the correct data types
    public DeliveryAdapter(ArrayList<String> customerNames, ArrayList<Boolean> moneyStatus) {
        this.customerNames = customerNames;
        this.moneyStatus = moneyStatus;
    }

    @NonNull
    @Override
    public DeliveryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        DeliveryItemBinding binding = DeliveryItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new DeliveryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DeliveryViewHolder holder, int position) {
        holder.bind(position);
    }

    @Override
    public int getItemCount() {
        return customerNames.size();
    }

    class DeliveryViewHolder extends RecyclerView.ViewHolder {
        private final DeliveryItemBinding binding;

        DeliveryViewHolder(DeliveryItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(int position) {
            // Set customer name
            binding.customerName.setText(customerNames.get(position));

            // Set payment status text
            if (moneyStatus.get(position)) {
                binding.statusMoney.setText("Received");
            } else {
                binding.statusMoney.setText("Not Received");
            }

            // Define colors for payment status
            Map<Boolean, Integer> colorMap = new HashMap<>();
            colorMap.put(true, Color.GREEN); // Payment received
            colorMap.put(false, Color.RED);  // Payment not received

            // Check if the key exists in the map and set the color accordingly
            int color = colorMap.containsKey(moneyStatus.get(position))
                    ? colorMap.get(moneyStatus.get(position))
                    : Color.BLACK;

            binding.statusMoney.setTextColor(color);
            binding.statusColor.setBackgroundTintList(ColorStateList.valueOf(color));
        }
    }
}