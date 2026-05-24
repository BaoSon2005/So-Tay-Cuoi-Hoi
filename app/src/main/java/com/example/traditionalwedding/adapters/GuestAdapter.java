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
import java.util.Locale;

public class GuestAdapter extends RecyclerView.Adapter<GuestAdapter.ViewHolder> {

    public interface OnGuestInteractionListener {
        void onGuestClicked(int position);

        void onGuestLongClicked(int position);
    }

    private final List<Guest> guests = new ArrayList<>();
    private final OnGuestInteractionListener listener;

    public GuestAdapter(OnGuestInteractionListener listener) {
        this.listener = listener;
    }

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
        return new ViewHolder(binding, listener);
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
        private final OnGuestInteractionListener listener;

        ViewHolder(ItemGuestBinding binding, OnGuestInteractionListener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        void bind(Guest guest) {
            binding.tvGuestInitials.setText(createInitials(guest.getName()));
            binding.tvGuestName.setText(guest.getName());
            binding.tvGuestMeta.setText(guest.getPhone().isEmpty()
                    ? guest.getGuestCount() + " người"
                    : guest.getPhone() + " · " + guest.getGuestCount() + " người");
            binding.tvGuestStatus.setText(guest.isConfirmed() ? "Đã xác nhận" : "Chờ phản hồi");

            int colorRes = guest.isConfirmed() ? R.color.chart_green : R.color.gold;
            int color = ContextCompat.getColor(binding.getRoot().getContext(), colorRes);
            binding.tvGuestInitials.setBackgroundTintList(ColorStateList.valueOf(color));

            binding.getRoot().setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onGuestClicked(position);
                }
            });
            binding.getRoot().setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onGuestLongClicked(position);
                }
                return true;
            });
        }

        private String createInitials(String name) {
            String trimmed = name == null ? "" : name.trim();
            if (trimmed.isEmpty()) {
                return "KM";
            }

            String[] parts = trimmed.split("\\s+");
            if (parts.length == 1) {
                return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
            }
            return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase(Locale.ROOT);
        }
    }
}
