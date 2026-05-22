package com.example.traditionalwedding.adapters;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.traditionalwedding.databinding.ItemBudgetBinding;
import com.example.traditionalwedding.models.BudgetItem;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.ViewHolder> {

    private final List<BudgetItem> list;
    private final DecimalFormat moneyFormat;

    public BudgetAdapter(List<BudgetItem> list) {
        this.list = list;
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator('.');
        moneyFormat = new DecimalFormat("#,###", symbols);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBudgetBinding binding = ItemBudgetBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(list.get(position), moneyFormat);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        private final ItemBudgetBinding binding;

        ViewHolder(ItemBudgetBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(BudgetItem item, DecimalFormat moneyFormat) {
            binding.tvBudgetCategory.setText(item.getCategory());
            binding.tvBudgetNote.setText(item.getNote() + " · Dự kiến: " + formatMoney(moneyFormat, item.getPlannedAmount()));
            binding.tvBudgetDate.setText(item.getDate());
            binding.tvBudgetAmount.setText("- " + formatMoney(moneyFormat, item.getSpentAmount()));
            binding.tvBudgetMethod.setText(item.getPaymentMethod());
            binding.ivBudgetIcon.setImageResource(item.getIconResId());
            binding.iconContainer.setBackgroundTintList(ColorStateList.valueOf(item.getColor()));
        }

        private String formatMoney(DecimalFormat moneyFormat, double amount) {
            return moneyFormat.format(Math.round(amount)) + " đ";
        }
    }
}
