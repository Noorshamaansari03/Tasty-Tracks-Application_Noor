package com.example.tastytracks;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.example.tastytracks.databinding.FragmentCongratsBottomSheetBinding;

public class congratsBottomSheet extends BottomSheetDialogFragment {

    private FragmentCongratsBottomSheetBinding binding;

    public congratsBottomSheet() {
        // Required empty public constructor
    }

    public static congratsBottomSheet newInstance() {
        return new congratsBottomSheet();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCongratsBottomSheetBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        // Set up click listener for goHome button
        binding.goHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), MainActivity.class);
                startActivity(intent);
                dismiss(); // Dismiss the bottom sheet fragment
            }
        });

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
