package com.example.admintastytracks.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.admintastytracks.databinding.ItemItemBinding;
import com.example.admintastytracks.model.AllMenu;

import java.util.List;

public class MenuItemAdapter extends RecyclerView.Adapter<MenuItemAdapter.AddItemViewHolder> {

    private Context context;
    private List<AllMenu> menuList;
    private final int[] itemQuantities;
    private OnDeleteClickListener onDeleteClickListener;

    // Constructor for adapter
    public MenuItemAdapter(Context context, List<AllMenu> menuList, OnDeleteClickListener onDeleteClickListener) {
        this.context = context;
        this.menuList = menuList;
        this.itemQuantities = new int[menuList.size()];
        this.onDeleteClickListener = onDeleteClickListener;

        // Initialize all quantities to 1
        for (int i = 0; i < itemQuantities.length; i++) {
            itemQuantities[i] = 1;
        }
    }

    @NonNull
    @Override
    public AddItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemItemBinding binding = ItemItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new AddItemViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AddItemViewHolder holder, int position) {
        holder.bind(position);
    }

    @Override
    public int getItemCount() {
        return menuList.size();
    }

    class AddItemViewHolder extends RecyclerView.ViewHolder {
        private final ItemItemBinding binding;

        public AddItemViewHolder(ItemItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(int position) {
            AllMenu menuItem = menuList.get(position);
            Uri uri = Uri.parse(menuItem.getFoodImage());

            binding.foodNameTextView.setText(menuItem.getFoodName());
            binding.fooditemPrice.setText(menuItem.getFoodPrice());
            Glide.with(context).load(uri).into(binding.foodImageView);
            binding.foodQuantity.setText(String.valueOf(itemQuantities[position]));

            // Set up the click listeners for the buttons
            binding.minusButton.setOnClickListener(v -> decreaseQuantity(position));
            binding.plusButton.setOnClickListener(v -> increaseQuantity(position));
            binding.deleteButton.setOnClickListener(v -> {
                if (onDeleteClickListener != null) {
                    onDeleteClickListener.onDeleteClick(position);
                }
            });
        }

        private void increaseQuantity(int position) {
            if (itemQuantities[position] < 10) {
                itemQuantities[position]++;
                binding.foodQuantity.setText(String.valueOf(itemQuantities[position]));
            }
        }

        private void decreaseQuantity(int position) {
            if (itemQuantities[position] > 1) {
                itemQuantities[position]--;
                binding.foodQuantity.setText(String.valueOf(itemQuantities[position]));
            }
        }

        // Remove item from list and update the adapter
        private void deleteItem(int position) {
            menuList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, menuList.size());
        }
    }

    // Interface for delete item listener
    public interface OnDeleteClickListener {
        void onDeleteClick(int position);
    }
}
