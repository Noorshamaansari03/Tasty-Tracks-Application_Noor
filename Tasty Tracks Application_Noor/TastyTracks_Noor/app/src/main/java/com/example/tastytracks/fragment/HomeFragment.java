package com.example.tastytracks.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.interfaces.ItemClickListener;
import com.denzcoskun.imageslider.models.SlideModel;
import com.example.tastytracks.MenuBottomSheetFragment;
import com.example.tastytracks.R;
import com.example.tastytracks.adapter.MenuAdapter;
import com.example.tastytracks.databinding.FragmentHomeBinding;
import com.example.tastytracks.model.MenuItem;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private FirebaseDatabase database;
    private List<MenuItem> menuItems;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Any additional setup that doesn't involve the view can go here
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment using view binding
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        // Set up view menu button click listener
        binding.viewMenu.setOnClickListener(v -> {
            MenuBottomSheetFragment bottomSheetDialog = new MenuBottomSheetFragment();
            bottomSheetDialog.show(getParentFragmentManager(), null);
        });

        // Retrieve and display popular menu items
        retrieveAndDisplayMenuPopularItems();

        // Set up image slider
        ArrayList<SlideModel> imageList = new ArrayList<>();
        imageList.add(new SlideModel(R.drawable.car1, ScaleTypes.FIT));
        imageList.add(new SlideModel(R.drawable.car2, ScaleTypes.FIT));
        imageList.add(new SlideModel(R.drawable.car3, ScaleTypes.FIT));

        ImageSlider imageSlider = view.findViewById(R.id.image_slider);
        imageSlider.setImageList(imageList);

        imageSlider.setItemClickListener(new ItemClickListener() {
            @Override
            public void onItemSelected(int position) {
                String itemMessage = "Selected Image " + position;
                Toast.makeText(requireContext(), itemMessage, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void doubleClick(int position) {
                // This method is not used, can be left empty
            }
        });

        return view;
    }

    private void retrieveAndDisplayMenuPopularItems() {
        // Get reference to the database
        database = FirebaseDatabase.getInstance();
        DatabaseReference foodRef = database.getReference().child("menu");
        menuItems = new ArrayList<>();

        // Retrieve data from database
        foodRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot foodSnapshot : snapshot.getChildren()) {
                    MenuItem menuItem = foodSnapshot.getValue(MenuItem.class);
                    if (menuItem != null) {
                        menuItems.add(menuItem);
                    }
                }
                // Display random popular items
                randomPopularItems();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle potential errors here
            }
        });
    }

    private void randomPopularItems() {
        // Create a shuffled list of menu items
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < menuItems.size(); i++) {
            indices.add(i);
        }
        Collections.shuffle(indices);

        int numItemsToShow = Math.min(10, menuItems.size());
        List<MenuItem> subsetMenuItems = new ArrayList<>();
        for (int i = 0; i < numItemsToShow; i++) {
            subsetMenuItems.add(menuItems.get(indices.get(i)));
        }

        setPopularItemsAdapter(subsetMenuItems);
    }

    private void setPopularItemsAdapter(List<MenuItem> subsetMenuItems) {
        MenuAdapter adapter = new MenuAdapter(requireContext(), subsetMenuItems);
        binding.popularRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.popularRecyclerView.setAdapter(adapter);
    }
}
