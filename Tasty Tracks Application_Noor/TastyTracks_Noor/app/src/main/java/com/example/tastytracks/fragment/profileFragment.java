package com.example.tastytracks.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.tastytracks.databinding.FragmentProfileBinding;
import com.example.tastytracks.model.UserModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;

public class profileFragment extends Fragment {

    private FirebaseAuth auth;
    private DatabaseReference database;
    private FragmentProfileBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentProfileBinding.inflate(inflater, container, false);

        // Initialize FirebaseAuth and DatabaseReference
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();

        // Set initial state
        binding.profileName.setEnabled(false);
        binding.profileEmail.setEnabled(false);
        binding.profileAdd.setEnabled(false);
        binding.profileNo.setEnabled(false);

        // Initially hide the Save Info button
        binding.saveInfoBtn.setVisibility(View.GONE);

        // Set up the Edit button click listener
        binding.editBtn.setOnClickListener(v -> {
            boolean isEditable = !binding.profileName.isEnabled();
            // Toggle the edit state
            binding.profileName.setEnabled(isEditable);
            binding.profileEmail.setEnabled(isEditable);
            binding.profileAdd.setEnabled(isEditable);
            binding.profileNo.setEnabled(isEditable);

            // Show or hide the Save Info button based on edit state
            binding.saveInfoBtn.setVisibility(isEditable ? View.VISIBLE : View.GONE);
        });

        // Set up the Save Info button click listener
        binding.saveInfoBtn.setOnClickListener(v -> {
            String name = binding.profileName.getText().toString();
            String email = binding.profileEmail.getText().toString();
            String address = binding.profileAdd.getText().toString();
            String number = binding.profileNo.getText().toString();

            // Update user data
            updateUserData(name, email, address, number);
        });

        // Load user data
        setUserData();

        return binding.getRoot();
    }

    private void updateUserData(String name, String email, String address, String number) {
        String userId = auth.getCurrentUser().getUid();
        if (userId != null) {
            DatabaseReference userReference = database.child("Users").child(userId);
            HashMap<String, String> userData = new HashMap<>();
            userData.put("name", name);
            userData.put("email", email);
            userData.put("address", address);
            userData.put("number", number);

            userReference.setValue(userData)
                    .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Profile update failed", Toast.LENGTH_SHORT).show());
        }
    }

    private void setUserData() {
        String userId = auth.getCurrentUser().getUid();
        if (userId != null) {
            DatabaseReference userReference = database.child("Users").child(userId);

            userReference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        UserModel userProfile = snapshot.getValue(UserModel.class);
                        if (userProfile != null) {
                            binding.profileName.setText(userProfile.getName());
                            binding.profileAdd.setText(userProfile.getAddress());
                            binding.profileEmail.setText(userProfile.getEmail());
                            binding.profileNo.setText(userProfile.getNumber());
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    // Handle possible errors.
                }
            });
        }
    }
}
