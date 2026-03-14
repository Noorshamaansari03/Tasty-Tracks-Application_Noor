package com.example.tastytracks.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tastytracks.databinding.MenuItemBinding;
import com.example.tastytracks.model.MenuItem;
import com.example.tastytracks.DetailActivity;

import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {

    private List<MenuItem> menuItems;
    private Context context;

    public MenuAdapter(Context context, List<MenuItem> menuItems) {
        this.context = context;
        this.menuItems = menuItems;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        MenuItemBinding binding = MenuItemBinding.inflate(inflater, parent, false);
        return new MenuViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        MenuItem menuItem = menuItems.get(position);
        holder.bind(menuItem);
    }

    @Override
    public int getItemCount() {
        return menuItems.size();
    }

    public class MenuViewHolder extends RecyclerView.ViewHolder {

        private MenuItemBinding binding;

        public MenuViewHolder(MenuItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            // Set up the click listener
            binding.getRoot().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        openDetailActivity(position);
                    }
                }
            });
        }

        public void bind(MenuItem menuItem) {
            binding.menufoodname.setText(menuItem.getFoodName());
            binding.menuprice.setText(menuItem.getFoodPrice());
            Uri uri = Uri.parse(menuItem.getFoodImage());
            Glide.with(context).load(uri).into(binding.menuimage);
        }

        private void openDetailActivity(int position) {
            MenuItem menuItem = menuItems.get(position);

            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("MenuItemName", menuItem.getFoodName());
            intent.putExtra("MenuItemImage", menuItem.getFoodImage());
            intent.putExtra("MenuItemPrice", menuItem.getFoodPrice());
            intent.putExtra("MenuItemDescription", menuItem.getFoodDescription());
            intent.putExtra("MenuItemIngredients", menuItem.getFoodIngredient());

            context.startActivity(intent);
        }
    }
}
