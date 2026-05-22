package com.example.traditionalwedding.adapters;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.traditionalwedding.R;
import com.example.traditionalwedding.databinding.ItemGuestBinding;
import com.example.traditionalwedding.models.Guest;

import java.util.ArrayList;
import java.util.List;

public class GuestAdapter extends RecyclerView.Adapter<GuestAdapter.ViewHolder> {

    private final List<Guest> guests = new ArrayList<>();

    public void submitList(List<Guest> newGuests) {
        guests.clear();
        guests.addAll(newGuests);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGuestBinding binding = ItemGuestBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(guests.get(position));
    }

    @Override
    public int getItemCount() {
        return guests.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        private final ItemGuestBinding binding;

        ViewHolder(ItemGuestBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Guest guest) {
            binding.tvGuestInitials.setText(createInitials(guest.getName()));
            binding.tvGuestName.setText(guest.getName());
            binding.tvGuestMeta.setText(guest.getSide() + " · " + guest.getTotalPeople() + " người");
            binding.tvGuestTable.setText(guest.getTableName());
            binding.tvGuestStatus.setText(guest.isConfirmed() ? "Đã xác nhận" : "Chờ phản hồi");

            int colorRes = R.color.gold;
            if (Guest.SIDE_NOI.equals(guest.getSide())) {
                colorRes = R.color.gold;
            } else if (Guest.SIDE_NGOAI.equals(guest.getSide())) {
                colorRes = R.color.chart_green;
            } else if (Guest.SIDE_FRIENDS.equals(guest.getSide())) {
                colorRes = R.color.surface_muted;
            }
            int color = ContextCompat.getColor(binding.getRoot().getContext(), colorRes);
            binding.tvGuestInitials.setBackgroundTintList(ColorStateList.valueOf(color));
        }

        private String createInitials(String name) {
            String[] parts = name.trim().split("\\s+");
            if (parts.length == 0) {
                return "";
            }
            if (parts.length == 1) {
                return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
            }
            return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
        }
    }
}
