package com.example.tastytracks.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tastytracks.databinding.CartItemBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<String> cartItems;
    private List<String> cartItemPrices;
    private List<String> cartImages;
    private List<String> cartDescription;
    private List<Integer> cartQuantities;
    private List<String> cartIngredients;
    private Context context;

    private DatabaseReference cartRef;
    private FirebaseAuth auth;

    public CartAdapter(Context context, List<String> cartItems, List<String> cartItemPrices, List<String> cartImages, List<String> cartDescription, List<Integer> cartQuantities, List<String> cartIngredients) {
        this.context = context;
        this.cartItems = cartItems;
        this.cartItemPrices = cartItemPrices;
        this.cartImages = cartImages;
        this.cartDescription = cartDescription;
        this.cartQuantities = cartQuantities;
        this.cartIngredients = cartIngredients;

        auth = FirebaseAuth.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
        cartRef = database.getReference().child("Users").child(userId).child("Cart Items");
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        CartItemBinding binding = CartItemBinding.inflate(inflater, parent, false);
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(position);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public List<Integer> getUpdatedItemQuantities() {
        List<Integer> itemQuantities = new ArrayList<>(cartQuantities);
        return itemQuantities;
    }

    public class CartViewHolder extends RecyclerView.ViewHolder {
        private CartItemBinding binding;

        public CartViewHolder(CartItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(int position) {
            int quantity = cartQuantities.get(position);
            binding.cartfoodname.setText(cartItems.get(position));
            binding.cartitemprice.setText(cartItemPrices.get(position));
            Uri uri = Uri.parse(cartImages.get(position));
            Glide.with(context).load(uri).into(binding.cartimage);
            binding.quantity.setText(String.valueOf(quantity));

            binding.minus.setOnClickListener(view -> updateQuantity(position, -1));
            binding.plus.setOnClickListener(view -> updateQuantity(position, 1));
            binding.delete.setOnClickListener(view -> deleteItem(position));
        }

        private void updateQuantity(int position, int delta) {
            int newQuantity = cartQuantities.get(position) + delta;
            if (newQuantity > 0 && newQuantity <= 10) {
                cartQuantities.set(position, newQuantity);
                binding.quantity.setText(String.valueOf(newQuantity));
                updateQuantityInFirebase(position, newQuantity);
            }
        }

        private void updateQuantityInFirebase(int position, int quantity) {
            getUniqueKeyAtPosition(position, uniqueKey -> {
                if (uniqueKey != null) {
                    cartRef.child(uniqueKey).child("foodQuantity").setValue(quantity)
                            .addOnSuccessListener(aVoid -> Toast.makeText(context, "Quantity updated", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(context, "Failed to update quantity", Toast.LENGTH_SHORT).show());
                }
            });
        }

        private void deleteItem(int position) {
            getUniqueKeyAtPosition(position, uniqueKey -> {
                if (uniqueKey != null) {
                    cartRef.child(uniqueKey).removeValue().addOnSuccessListener(aVoid -> {
                        cartItems.remove(position);
                        cartImages.remove(position);
                        cartItemPrices.remove(position);
                        cartDescription.remove(position);
                        cartQuantities.remove(position);
                        cartIngredients.remove(position);

                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, cartItems.size());

                        Toast.makeText(context, "Item removed successfully", Toast.LENGTH_SHORT).show();
                    }).addOnFailureListener(e -> {
                        Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show();
                    });
                }
            });
        }

        private void getUniqueKeyAtPosition(int positionRetrieve, OnCompleteListener<String> onComplete) {
            cartRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    String uniqueKey = null;
                    int index = 0;
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        if (index == positionRetrieve) {
                            uniqueKey = dataSnapshot.getKey();
                            break;
                        }
                        index++;
                    }
                    onComplete.onComplete(uniqueKey);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        }
    }

    interface OnCompleteListener<T> {
        void onComplete(T result);
    }
}
