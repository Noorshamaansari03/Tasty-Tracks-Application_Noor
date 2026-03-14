package com.example.admintastytracks;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.admintastytracks.databinding.ActivitySignupBinding;
import com.example.admintastytracks.model.UserModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Arrays;
import java.util.List;

public class SignupActivity extends AppCompatActivity {

    private ActivitySignupBinding binding;
    private FirebaseAuth auth;
    private DatabaseReference database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize FirebaseAuth and DatabaseReference
        database = FirebaseDatabase.getInstance().getReference();
        auth = FirebaseAuth.getInstance();

        binding.haveac.setOnClickListener(v -> {
            startActivity(new Intent(SignupActivity.this, LoginActivity.class));
            finish();
        });

        binding.createAccountBtn.setOnClickListener(v -> {
            // Get text from EditText fields
            String userName = binding.name.getText().toString();
            String userEmail = binding.mail.getText().toString().trim();
            String userPassword = binding.password.getText().toString().trim();

            if (userName.isEmpty() || userEmail.isEmpty() || userPassword.isEmpty()) {
                Toast.makeText(SignupActivity.this, "Please fill the fields", Toast.LENGTH_SHORT).show();
            } else {
                auth.createUserWithEmailAndPassword(userEmail, userPassword)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                saveUserData(userName, userEmail, userPassword);
                            } else {
                                Toast.makeText(SignupActivity.this, "Account creation failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        List<String> locationList = Arrays.asList("Mumbai", "Pune", "Nashik", "Ratnagiri");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, locationList);
        AutoCompleteTextView autoCompleteTextView = binding.lostOfLoc;
        autoCompleteTextView.setAdapter(adapter);
    }

    private void saveUserData(String userName, String userEmail, String userPassword) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            UserModel user = new UserModel(userName, userEmail, userPassword);
            database.child("Users").child(userId).setValue(user)
                    .addOnSuccessListener(aVoid -> {
                        // Show success message and redirect to LoginActivity
                        Toast.makeText(SignupActivity.this, "Account created successfully", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(SignupActivity.this, LoginActivity.class));
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(SignupActivity.this, "Failed to save data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            Toast.makeText(SignupActivity.this, "User not authenticated", Toast.LENGTH_SHORT).show();
        }
    }
}
