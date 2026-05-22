package com.example.traditionalwedding.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.traditionalwedding.databinding.ItemChecklistBinding;
import com.example.traditionalwedding.models.Task;

import java.util.List;

public class ChecklistAdapter extends RecyclerView.Adapter<ChecklistAdapter.ViewHolder> {

    public interface OnTaskCheckedListener {
        void onTaskChecked();
    }

    private final List<Task> tasks;
    private final OnTaskCheckedListener listener;

    public ChecklistAdapter(List<Task> tasks, OnTaskCheckedListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChecklistBinding binding = ItemChecklistBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String previousGroup = position > 0 ? tasks.get(position - 1).getGroupName() : "";
        holder.bind(tasks.get(position), !tasks.get(position).getGroupName().equals(previousGroup), listener);
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        private final ItemChecklistBinding binding;

        ViewHolder(ItemChecklistBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Task task, boolean showGroupHeader, OnTaskCheckedListener listener) {
            binding.groupHeader.setVisibility(showGroupHeader ? View.VISIBLE : View.GONE);
            binding.tvGroupTitle.setText(task.getGroupName());
            binding.ivGroupIcon.setImageResource(task.getIconResId());
            binding.tvTaskName.setText(task.getTaskName());
            binding.tvTaskDetail.setText(task.getDetail());

            binding.checkCompleted.setOnCheckedChangeListener(null);
            binding.checkCompleted.setChecked(task.isCompleted());
            applyCompletedStyle(task.isCompleted());

            binding.checkCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
                task.setCompleted(isChecked);
                applyCompletedStyle(isChecked);
                listener.onTaskChecked();
            });

            binding.taskRow.setOnClickListener(v -> binding.checkCompleted.setChecked(!binding.checkCompleted.isChecked()));
        }

        private void applyCompletedStyle(boolean completed) {
            if (completed) {
                binding.tvTaskName.setPaintFlags(binding.tvTaskName.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                binding.tvTaskName.setAlpha(0.55f);
                binding.tvTaskDetail.setAlpha(0.55f);
            } else {
                binding.tvTaskName.setPaintFlags(binding.tvTaskName.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                binding.tvTaskName.setAlpha(1f);
                binding.tvTaskDetail.setAlpha(1f);
            }
        }
    }
}
