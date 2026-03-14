package com.example.admintastytracks.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.admintastytracks.databinding.OrderDetailItemBinding;

import java.util.List;

public class OrderDetailsAdapter extends RecyclerView.Adapter<OrderDetailsAdapter.OrderDetailsViewHolder> {

    private Context context;
    private List<String> foodNames;
    private List<Integer> foodQuantities;
    private List<String> foodImages;
    private List<Integer> foodPrices; // Change to List<Integer>

    // Constructor for initializing the adapter with data
    public OrderDetailsAdapter(Context context, List<String> foodNames, List<Integer> foodQuantities,
                               List<String> foodImages, List<Integer> foodPrices) { // Change to List<Integer>
        this.context = context;
        this.foodNames = foodNames;
        this.foodQuantities = foodQuantities;
        this.foodImages = foodImages;
        this.foodPrices = foodPrices; // Change to List<Integer>
    }

    // ViewHolder class to bind data to each item view
    public static class OrderDetailsViewHolder extends RecyclerView.ViewHolder {
        private OrderDetailItemBinding binding;

        public OrderDetailsViewHolder(OrderDetailItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        // Bind the data to the views
        public void bind(Context context, String foodName, int foodQuantity, String foodImage, int foodPrice) {
            binding.foodName.setText(foodName);
            binding.foodQuantities.setText(String.valueOf(foodQuantity));
            Uri uri = Uri.parse(foodImage); // Convert image URL string to URI
            Glide.with(context).load(uri).into(binding.foodImage);
            binding.foodPrice.setText(String.valueOf(foodPrice));
        }
    }

    @NonNull
    @Override
    public OrderDetailsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item layout using view binding
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        OrderDetailItemBinding binding = OrderDetailItemBinding.inflate(inflater, parent, false);
        return new OrderDetailsViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderDetailsViewHolder holder, int position) {
        // Bind data to the views for each item
        holder.bind(context, foodNames.get(position), foodQuantities.get(position), foodImages.get(position), foodPrices.get(position));
    }

    @Override
    public int getItemCount() {
        return foodNames.size(); // Return the size of the food list
    }
}
