package com.example.tastytracks;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.tastytracks.adapter.NotificationAdapter;
import com.example.tastytracks.databinding.FragmentNotificationBottonFragmentBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NotificationBottomFragment extends BottomSheetDialogFragment {

    private FragmentNotificationBottonFragmentBinding binding;

    public NotificationBottomFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentNotificationBottonFragmentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        List<String> notifications = new ArrayList<>(Arrays.asList(
                "Your order has been Cancelled Successfully",
                "Order has been taken by the driver",
                "Congrats Your Order Placed"
        ));

        List<Integer> notificationImages = new ArrayList<>(Arrays.asList(
                R.drawable.cancelled,
                R.drawable.tracking,
                R.drawable.firework
        ));

        NotificationAdapter adapter = new NotificationAdapter(notifications, notificationImages);

        binding.notificationRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.notificationRecyclerView.setAdapter(adapter);
    }
}
