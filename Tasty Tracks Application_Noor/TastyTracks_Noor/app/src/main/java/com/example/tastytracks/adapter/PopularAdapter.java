package com.example.tastytracks.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tastytracks.databinding.PopularBinding;
import com.example.tastytracks.DetailActivity;

import java.util.List;

public class PopularAdapter extends RecyclerView.Adapter<PopularAdapter.PopularViewHolder> {

    private List<String> popularItems;
    private List<Integer> images;
    private List<String> prices;
    private Context context;

    public PopularAdapter(Context context, List<String> popularItems, List<Integer> images, List<String> prices) {
        this.context = context;
        this.popularItems = popularItems;
        this.images = images;
        this.prices = prices;
    }

    @NonNull
    @Override
    public PopularViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        PopularBinding binding = PopularBinding.inflate(inflater, parent, false);
        return new PopularViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PopularViewHolder holder, int position) {
        String item = popularItems.get(position);
        Integer image = images.get(position);
        String price = prices.get(position);
        holder.bind(item, image, price);

        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("menuItemName", item);
            intent.putExtra("menuImage", image);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return popularItems.size();
    }

    public class PopularViewHolder extends RecyclerView.ViewHolder {

        private PopularBinding binding;

        public PopularViewHolder(PopularBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(String item, Integer image, String price) {
            binding.foodname.setText(item);
            binding.price.setText(price);
            binding.foodimage.setImageResource(image);
        }
    }
}
