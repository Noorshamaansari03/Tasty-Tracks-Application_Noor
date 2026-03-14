package com.example.tastytracks;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tastytracks.databinding.ActivityChooselocBinding;

public class chooseloc_activity extends AppCompatActivity {

    private ActivityChooselocBinding locxml;
    private String[] locationList;
    private String selectedLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        locxml = ActivityChooselocBinding.inflate(getLayoutInflater());
        setContentView(locxml.getRoot());

        locationList = new String[]{"Mumbai", "Pune", "Nashik", "Satara", "Nagpur"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, locationList);

        AutoCompleteTextView autocomtv = locxml.listOfLocation;
        autocomtv.setAdapter(adapter);

        // Handle the location selection
        autocomtv.setOnItemClickListener((parent, view, position, id) -> {
            selectedLocation = parent.getItemAtPosition(position).toString();
        });

        locxml.continueButton.setOnClickListener(v -> {
            // Assuming location selection is handled and validated here
            boolean locationSelected = selectedLocation != null; // Replace with actual location selection logic

            if (locationSelected) {
                Intent intent = new Intent(chooseloc_activity.this, MainActivity.class);
                startActivity(intent);
                finish(); // Close chooseloc_activity after transition
            } else {
                Toast.makeText(chooseloc_activity.this, "Please select a location", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
