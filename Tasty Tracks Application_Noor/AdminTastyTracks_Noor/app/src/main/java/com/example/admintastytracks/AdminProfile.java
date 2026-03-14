package com.example.admintastytracks;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.admintastytracks.databinding.ActivityAdminProfileBinding;
import com.example.admintastytracks.model.UserModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AdminProfile extends AppCompatActivity {

    private ActivityAdminProfileBinding binding;
    private boolean isEnable = false;

    private FirebaseAuth auth;
    private FirebaseDatabase database;
    private DatabaseReference adminReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase instances
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();
        adminReference = database.getReference("Users");

        binding.backBtn.setOnClickListener(v -> finish());

        binding.saveInfoButton.setOnClickListener(view -> updateUserData());

        // Disable editing by default
        setEditingEnabled(false);

        binding.editButton.setOnClickListener(v -> {
            isEnable = !isEnable;
            setEditingEnabled(isEnable);
            if (isEnable) {
                binding.name.requestFocus();
            }
            binding.saveInfoButton.setEnabled(isEnable);
        });

        // Retrieve user data when activity starts
        retrieveUserData();
    }

    private void updateUserData() {
        String updateName = binding.name.getText().toString();
        String updateEmail = binding.email.getText().toString();
        String updatePassword = binding.password.getText().toString();
        String updateAddress = binding.address.getText().toString();
        String updatePhone = binding.phone.getText().toString();

        String currentUserUid = auth.getCurrentUser().getUid();

        if (currentUserUid != null) {
            DatabaseReference userReference = adminReference.child(currentUserUid);
            userReference.child("name").setValue(updateName);
            userReference.child("email").setValue(updateEmail);
            userReference.child("password").setValue(updatePassword);
            userReference.child("address").setValue(updateAddress);
            userReference.child("phone").setValue(updatePhone);

            // Update Firebase Authentication details
            if (auth.getCurrentUser() != null) {
                auth.getCurrentUser().updateEmail(updateEmail)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(this, "Email Updated", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Email Update Failed", Toast.LENGTH_SHORT).show();
                            }
                        });

                auth.getCurrentUser().updatePassword(updatePassword)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(this, "Password Updated", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Password Update Failed", Toast.LENGTH_SHORT).show();
                            }
                        });
            }

            Toast.makeText(this, "Profile Updated Successfully", Toast.LENGTH_SHORT).show();
        }
    }

    private void setEditingEnabled(boolean enabled) {
        binding.name.setEnabled(enabled);
        binding.address.setEnabled(enabled);
        binding.email.setEnabled(enabled);
        binding.phone.setEnabled(enabled);
        binding.password.setEnabled(enabled);

        binding.saveInfoButton.setEnabled(enabled);
    }

    private void retrieveUserData() {
        String currentUserUid = auth.getCurrentUser().getUid();

        if (currentUserUid != null) {
            DatabaseReference userReference = adminReference.child(currentUserUid);
            userReference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String ownerName = snapshot.child("name").getValue(String.class);
                        String email = snapshot.child("email").getValue(String.class);
                        String password = snapshot.child("password").getValue(String.class);
                        String address = snapshot.child("address").getValue(String.class);
                        String phone = snapshot.child("phone").getValue(String.class);

                        setDataToTextView(ownerName, email, password, address, phone);
                    }
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    // Handle any errors
                }
            });
        }
    }

    private void setDataToTextView(String ownerName, String email, String password, String address, String phone) {
        binding.name.setText(ownerName);
        binding.email.setText(email);
        binding.password.setText(password);
        binding.address.setText(address);
        binding.phone.setText(phone);
    }
}
