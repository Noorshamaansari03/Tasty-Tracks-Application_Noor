package com.example.tastytracks;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.tastytracks.adapter.MenuAdapter;
import com.example.tastytracks.databinding.FragmentMenubottomsheetBinding;
import com.example.tastytracks.model.MenuItem;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MenuBottomSheetFragment extends BottomSheetDialogFragment {

    private FragmentMenubottomsheetBinding binding;
    private FirebaseDatabase database;
    private List<MenuItem> menuItems;
    private MenuAdapter adapter;

    public MenuBottomSheetFragment() {
        // Required empty public constructor
    }

    public static MenuBottomSheetFragment newInstance() {
        return new MenuBottomSheetFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMenubottomsheetBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        binding.buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss(); // Dismiss the bottom sheet fragment
            }
        });

        menuItems = new ArrayList<>();
        retrieveMenuItems();

        binding.menuRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        return view;
    }

    private void retrieveMenuItems() {
        database = FirebaseDatabase.getInstance();
        DatabaseReference foodRef = database.getReference().child("menu");

        foodRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot foodSnapshot : snapshot.getChildren()) {
                    MenuItem menuItem = foodSnapshot.getValue(MenuItem.class);
                    if (menuItem != null) {
                        menuItems.add(menuItem);
                    }
                }
                // Once data is received, set to adapter
                setAdapter();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle potential errors here
            }
        });
    }

    private void setAdapter() {
        adapter = new MenuAdapter(getContext(), menuItems);
        binding.menuRecyclerView.setAdapter(adapter);
    }
}
