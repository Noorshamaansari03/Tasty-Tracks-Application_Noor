package com.example.tastytracks;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.ProcessLifecycleOwner;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import com.example.tastytracks.databinding.ActivityMainBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity implements LifecycleObserver {

    private ActivityMainBinding binding;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize View Binding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize FirebaseAuth
        auth = FirebaseAuth.getInstance();

        // Check authentication status on a background thread
        new Thread(() -> {
            if (auth.getCurrentUser() == null) {
                runOnUiThread(() -> {
                    // User is not logged in, redirect to login page
                    Intent intent = new Intent(MainActivity.this, login_activity.class);
                    startActivity(intent);
                    finish();
                });
            } else {
                // Set up the navigation controller
                NavController navController = Navigation.findNavController(this, R.id.fragmentContainerView6);
                BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
                NavigationUI.setupWithNavController(bottomNav, navController);

                // Handle bottom sheet notification button
                binding.notify.setOnClickListener(view -> {
                    NotificationBottomFragment bottomSheetDialog = new NotificationBottomFragment();
                    bottomSheetDialog.show(getSupportFragmentManager(), "NotificationBottomFragment");
                });
            }
        }).start();

        // Register as a lifecycle observer
        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
    }
}
