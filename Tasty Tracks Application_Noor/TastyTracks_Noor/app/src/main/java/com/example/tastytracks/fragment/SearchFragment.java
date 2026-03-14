package com.example.tastytracks.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tastytracks.adapter.MenuAdapter;
import com.example.tastytracks.databinding.FragmentSearchBinding;
import com.example.tastytracks.model.MenuItem;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {

    private FragmentSearchBinding binding;
    private MenuAdapter adapter;
    private FirebaseDatabase database;
    private List<MenuItem> originalMenuItem = new ArrayList<>();

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentSearchBinding.inflate(inflater, container, false);

        // Retrieve menu items from the database
        retrieveMenuItem();

        // Setup Search View
        setupSearchView();

        return binding.getRoot();
    }

    private void retrieveMenuItem() {
        database = FirebaseDatabase.getInstance();
        DatabaseReference foodReference = database.getReference().child("menu");

        foodReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                originalMenuItem.clear();  // Ensure list is clear before adding items
                for (DataSnapshot foodSnapshot : snapshot.getChildren()) {
                    MenuItem menuItem = foodSnapshot.getValue(MenuItem.class);
                    if (menuItem != null && menuItem.getFoodName() != null) {
                        originalMenuItem.add(menuItem);
                    }
                }
                showAllMenu();  // Call method to display menu items
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(requireContext(), "Failed to load menu items", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAllMenu() {
        // Show all the menu items after fetching them from Firebase
        setAdapter(originalMenuItem);
    }

    private void setAdapter(List<MenuItem> filteredMenuItems) {
        adapter = new MenuAdapter(requireContext(), filteredMenuItems);
        binding.menuRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false));
        binding.menuRecyclerView.setAdapter(adapter);
    }

    private void setupSearchView() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterMenuItems(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterMenuItems(newText);
                return true;
            }
        });
    }

    private void filterMenuItems(String query) {
        List<MenuItem> filteredMenuItems = new ArrayList<>();
        for (MenuItem item : originalMenuItem) {
            if (item.getFoodName() != null && item.getFoodName().toLowerCase().contains(query.toLowerCase())) {
                filteredMenuItems.add(item);
            }
        }
        setAdapter(filteredMenuItems);
    }

    public static SearchFragment newInstance() {
        return new SearchFragment();
    }
}
