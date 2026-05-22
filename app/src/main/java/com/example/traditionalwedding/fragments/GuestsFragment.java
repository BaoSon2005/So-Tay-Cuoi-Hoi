package com.example.traditionalwedding.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.traditionalwedding.R;
import com.example.traditionalwedding.adapters.GuestAdapter;
import com.example.traditionalwedding.databinding.FragmentGuestsBinding;
import com.example.traditionalwedding.models.Guest;

import java.util.ArrayList;
import java.util.List;

public class GuestsFragment extends Fragment {

    private FragmentGuestsBinding binding;
    private final List<Guest> allGuests = new ArrayList<>();
    private GuestAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentGuestsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupGuests();
        setupRecyclerView();
        setupFilters();
        applyFilter(R.id.chipAll);
    }

    private void setupGuests() {
        allGuests.clear();
        allGuests.add(new Guest("Nguyễn Văn An", "0901 234 567", Guest.SIDE_NOI, "Bàn 1", 2, 0, false));
        allGuests.add(new Guest("Nguyễn Văn Minh", "0902 345 678", Guest.SIDE_NOI, "Bàn 1", 1, 0, false));
        allGuests.add(new Guest("Lê Văn Cường", "0903 456 789", Guest.SIDE_NGOAI, "Bàn 2", 2, 0, true));
        allGuests.add(new Guest("Phạm Thị Dung", "0904 567 890", Guest.SIDE_FRIENDS, "Bàn 3", 1, 0, true));
        allGuests.add(new Guest("Trần Quốc Huy", "0905 678 901", Guest.SIDE_FRIENDS, "Bàn 3", 2, 1, false));
        allGuests.add(new Guest("Vũ Hoàng Nam", "0906 789 012", Guest.SIDE_NGOAI, "Bàn 2", 2, 0, true));
        allGuests.add(new Guest("Đỗ Đức Tài", "0907 890 123", Guest.SIDE_NOI, "Bàn 4", 1, 0, true));
        allGuests.add(new Guest("Bùi Lan Anh", "0908 901 234", Guest.SIDE_FRIENDS, "Bàn 5", 1, 1, false));
    }

    private void setupRecyclerView() {
        adapter = new GuestAdapter();
        binding.rvGuests.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvGuests.setAdapter(adapter);
    }

    private void setupFilters() {
        binding.guestFilterGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                applyFilter(checkedId);
            }
        });
    }

    private void applyFilter(int checkedId) {
        if (binding == null || adapter == null) {
            return;
        }

        String filter = "";
        if (checkedId == R.id.chipNoi) {
            filter = Guest.SIDE_NOI;
        } else if (checkedId == R.id.chipNgoai) {
            filter = Guest.SIDE_NGOAI;
        } else if (checkedId == R.id.chipFriends) {
            filter = Guest.SIDE_FRIENDS;
        }

        List<Guest> filtered = new ArrayList<>();
        for (Guest guest : allGuests) {
            if (filter.isEmpty() || filter.equals(guest.getSide())) {
                filtered.add(guest);
            }
        }

        adapter.submitList(filtered);
        updateSummary(filtered);
    }

    private void updateSummary(List<Guest> visibleGuests) {
        int totalPeople = 0;
        int confirmed = 0;
        for (Guest guest : visibleGuests) {
            totalPeople += guest.getTotalPeople();
            if (guest.isConfirmed()) {
                confirmed++;
            }
        }
        binding.tvGuestSummary.setText(
                totalPeople + " khách trong danh sách này, " + confirmed + "/" + visibleGuests.size() + " nhóm đã xác nhận"
        );
    }

    @Override
    public void onDestroyView() {
        binding.rvGuests.setAdapter(null);
        adapter = null;
        binding = null;
        super.onDestroyView();
    }
}
