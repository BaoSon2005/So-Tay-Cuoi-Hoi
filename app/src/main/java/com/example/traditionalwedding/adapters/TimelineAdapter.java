package com.example.traditionalwedding.adapters;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.traditionalwedding.R;
import com.example.traditionalwedding.databinding.ItemTimelineBinding;
import com.example.traditionalwedding.models.WeddingEvent;

import java.util.List;

public class TimelineAdapter extends RecyclerView.Adapter<TimelineAdapter.ViewHolder> {

    private final List<WeddingEvent> events;

    public TimelineAdapter(List<WeddingEvent> events) {
        this.events = events;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTimelineBinding binding = ItemTimelineBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(events.get(position), position == 0, position == events.size() - 1);
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        private final ItemTimelineBinding binding;

        ViewHolder(ItemTimelineBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(WeddingEvent event, boolean firstItem, boolean lastItem) {
            binding.tvTitle.setText(event.getTitle());
            binding.tvSubtitle.setText(event.getDescription());
            binding.tvDate.setText(event.getDateLabel());
            binding.ivEventIcon.setImageResource(event.getIconResId());
            binding.lineTop.setVisibility(firstItem ? View.INVISIBLE : View.VISIBLE);
            binding.lineBottom.setVisibility(lastItem ? View.INVISIBLE : View.VISIBLE);

            int red = ContextCompat.getColor(binding.getRoot().getContext(), R.color.primary_red);
            int redSoft = ContextCompat.getColor(binding.getRoot().getContext(), R.color.primary_red_soft);
            int green = ContextCompat.getColor(binding.getRoot().getContext(), R.color.success_green);
            int muted = ContextCompat.getColor(binding.getRoot().getContext(), R.color.text_muted);
            int surface = ContextCompat.getColor(binding.getRoot().getContext(), R.color.surface);
            int strokeLight = ContextCompat.getColor(binding.getRoot().getContext(), R.color.stroke_light);
            int white = ContextCompat.getColor(binding.getRoot().getContext(), R.color.white);

            binding.cardEvent.setCardBackgroundColor(surface);
            binding.cardEvent.setStrokeColor(strokeLight);
            binding.cardEvent.setStrokeWidth(1);
            binding.progressEvent.setVisibility(View.GONE);
            binding.tvStatus.setVisibility(View.GONE);
            binding.ivDone.setVisibility(View.GONE);
            binding.circleEvent.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(binding.getRoot().getContext(), R.color.surface_muted)
            ));
            binding.ivEventIcon.setImageTintList(ColorStateList.valueOf(muted));

            if (event.getStatus() == WeddingEvent.Status.COMPLETED) {
                binding.ivDone.setVisibility(View.VISIBLE);
                binding.circleEvent.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(binding.getRoot().getContext(), R.color.surface_muted)
                ));
                binding.ivEventIcon.setImageTintList(ColorStateList.valueOf(red));
                binding.tvSubtitle.setText("Đã hoàn thành");
                binding.ivDone.setBackgroundTintList(ColorStateList.valueOf(green));
                return;
            }

            if (event.getStatus() == WeddingEvent.Status.CURRENT) {
                binding.cardEvent.setStrokeColor(red);
                binding.cardEvent.setStrokeWidth(2);
                binding.tvStatus.setText("Sắp tới");
                binding.tvStatus.setVisibility(View.VISIBLE);
                binding.progressEvent.setProgress(event.getProgressPercent());
                binding.progressEvent.setVisibility(View.VISIBLE);
                binding.circleEvent.setBackgroundTintList(ColorStateList.valueOf(red));
                binding.ivEventIcon.setImageTintList(ColorStateList.valueOf(white));
                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(redSoft));
                return;
            }

            binding.tvSubtitle.setText(event.getDescription());
        }
    }
}
