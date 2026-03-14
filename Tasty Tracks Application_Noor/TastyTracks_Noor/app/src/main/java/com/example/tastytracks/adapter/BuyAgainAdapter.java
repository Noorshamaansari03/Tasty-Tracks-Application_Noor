package com.example.tastytracks.adapter;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tastytracks.databinding.BuyAgainItemBinding;

import java.util.List;

public class BuyAgainAdapter extends RecyclerView.Adapter<BuyAgainAdapter.BuyAgainViewHolder> {

    private final List<String> buyAgainFoodName;
    private final List<String> buyAgainFoodPrice;
    private final List<String> buyAgainFoodImage;
    private final Context context;

    public BuyAgainAdapter(List<String> buyAgainFoodName, List<String> buyAgainFoodPrice, List<String> buyAgainFoodImage, Context context) {
        this.buyAgainFoodName = buyAgainFoodName;
        this.buyAgainFoodPrice = buyAgainFoodPrice;
        this.buyAgainFoodImage = buyAgainFoodImage;
        this.context = context;
    }

    @NonNull
    @Override
    public BuyAgainViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        BuyAgainItemBinding binding = BuyAgainItemBinding.inflate(inflater, parent, false);
        return new BuyAgainViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BuyAgainViewHolder holder, int position) {
        String foodName = buyAgainFoodName.get(position);
        String foodPrice = buyAgainFoodPrice.get(position);
        String foodImage = buyAgainFoodImage.get(position);

        Log.d("AdapterBinding", "Binding item: " + foodName + ", " + foodPrice + ", " + foodImage);

        holder.bind(foodName, foodPrice, foodImage);
    }

    @Override
    public int getItemCount() {
        return buyAgainFoodName.size();
    }

    class BuyAgainViewHolder extends RecyclerView.ViewHolder {
        private final BuyAgainItemBinding binding;

        public BuyAgainViewHolder(BuyAgainItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(String foodName, String foodPrice, String foodImage) {
            binding.buyAgainFood.setText(foodName);
            binding.buyAgainPrice.setText(foodPrice);
            Uri uri = Uri.parse(foodImage);

            Glide.with(context)
                    .load(uri)
                    .into(binding.buyAgainImage);
        }
    }
}
