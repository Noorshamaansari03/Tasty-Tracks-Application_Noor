package com.example.admintastytracks;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.admintastytracks.databinding.ActivityAddItemBinding;
import com.example.admintastytracks.model.AllMenu;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

public class AddItemActivity extends AppCompatActivity {

    private ActivityAddItemBinding binding;
    private String foodName;
    private String foodPrice;
    private String foodDescription;
    private Uri foodImageUri = null;
    private String foodIngredient;
    private ActivityResultLauncher<String> pickImageLauncher;

    private FirebaseAuth auth;
    private DatabaseReference database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddItemBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance();

        // Initialize Firebase Database reference
        database = FirebaseDatabase.getInstance().getReference();

        binding.AddItemBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                foodName = binding.foodName.getText().toString().trim();
                foodPrice = binding.foodPrice.getText().toString().trim();
                foodDescription = binding.description.getText().toString().trim();
                foodIngredient = binding.ingredient.getText().toString().trim();

                if (!foodName.isEmpty() && !foodPrice.isEmpty() && !foodDescription.isEmpty() && !foodIngredient.isEmpty()) {
                    uploadData();
                    Toast.makeText(AddItemActivity.this, "Item Added Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddItemActivity.this, "Fill all the details", Toast.LENGTH_SHORT).show();
                }
            }
        });

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        binding.selectedImage.setImageURI(uri);
                        foodImageUri = uri;
                    }
                }
        );

        binding.selectImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickImageLauncher.launch("image/*");
            }
        });

        binding.backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AddItemActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }

    private void uploadData() {
        // Get a reference to the "menu" node in the database
        DatabaseReference menuRef = database.child("menu");

        // Generate a unique key for the new menu item
        String newItemKey = menuRef.push().getKey();

        if (foodImageUri != null) {
            StorageReference storageRef = FirebaseStorage.getInstance().getReference();
            StorageReference imageRef = storageRef.child("menu_images/" + newItemKey + ".jpg");
            UploadTask uploadTask = imageRef.putFile(foodImageUri);

            uploadTask.addOnSuccessListener(taskSnapshot -> imageRef.getDownloadUrl().addOnSuccessListener(downloadUrl -> {
                // Create a new menu item
                AllMenu newItem = new AllMenu(foodName, foodPrice, foodDescription, downloadUrl.toString(), foodIngredient);

                if (newItemKey != null) {
                    menuRef.child(newItemKey).setValue(newItem).addOnSuccessListener(aVoid ->
                            Toast.makeText(AddItemActivity.this, "Data uploaded successfully", Toast.LENGTH_SHORT).show()
                    ).addOnFailureListener(e ->
                            Toast.makeText(AddItemActivity.this, "Data upload failed", Toast.LENGTH_SHORT).show()
                    );
                }
            })).addOnFailureListener(e ->
                    Toast.makeText(AddItemActivity.this, "Image upload failed", Toast.LENGTH_SHORT).show()
            );

        } else {
            Toast.makeText(this, "Please select an Image", Toast.LENGTH_SHORT).show();
        }
    }
}


