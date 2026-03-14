package com.example.admintastytracks.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.admintastytracks.databinding.PendingOrdersItemBinding;
import java.util.List;

public class PendingOrderAdapter extends RecyclerView.Adapter<PendingOrderAdapter.PendingOrderViewHolder> {

    private final List<String> customerNames;
    private final List<String> quantity;
    private final List<String> foodImages;
    private final Context context;
    private final onItemClicked itemClicked;

    public PendingOrderAdapter(List<String> customerNames, List<String> quantity, List<String> foodImages, Context context, onItemClicked itemClicked) {
        this.customerNames = customerNames;
        this.quantity = quantity;
        this.foodImages = foodImages;
        this.context = context;
        this.itemClicked = itemClicked;
    }

    // Corrected interface syntax
    public interface onItemClicked {
        void onItemClickListener(int position);
        void onItemAcceptClickListener(int position);
        void onItemDispatchClickListener(int position);
    }

    @NonNull
    @Override
    public PendingOrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        PendingOrdersItemBinding binding = PendingOrdersItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new PendingOrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PendingOrderViewHolder holder, int position) {
        holder.bind(position);
    }

    @Override
    public int getItemCount() {
        return customerNames.size();
    }

    class PendingOrderViewHolder extends RecyclerView.ViewHolder {
        private final PendingOrdersItemBinding binding;
        private boolean isAccepted = false;

        PendingOrderViewHolder(PendingOrdersItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(int position) {
            binding.customerName.setText(customerNames.get(position));
            binding.foodQuantities.setText(quantity.get(position));

            // Correct usage of Uri and Glide
            String uriString = foodImages.get(position);
            Uri uri = Uri.parse(uriString);
            Glide.with(context).load(uri).into(binding.foodImage);

            binding.orderacceptButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!isAccepted) {
                        binding.orderacceptButton.setText("Dispatch");
                        isAccepted = true;
                        showToast("Order is accepted");
                        itemClicked.onItemAcceptClickListener(position);
                    } else {
                        customerNames.remove(getAdapterPosition());
                        notifyItemRemoved(getAdapterPosition());
                        showToast("Order is dispatched");
                        itemClicked.onItemDispatchClickListener(position);
                    }
                }
            });

            // Corrected onClickListener for itemView
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    itemClicked.onItemClickListener(getAdapterPosition());
                }
            });
        }

        private void showToast(String message) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }
    }
}
