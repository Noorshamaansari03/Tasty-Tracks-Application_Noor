package com.example.tastytracks;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tastytracks.databinding.ActivityStartBinding;

public class startActivity extends AppCompatActivity {

  ActivityStartBinding startxml;

        @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        startxml = ActivityStartBinding.inflate(getLayoutInflater());
        setContentView(startxml.getRoot());

        startxml.nxtbtn.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), login_activity.class));

        });

    }
}