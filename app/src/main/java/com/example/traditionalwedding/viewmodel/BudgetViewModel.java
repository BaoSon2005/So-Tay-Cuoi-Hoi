package com.example.traditionalwedding.viewmodel;

import androidx.lifecycle.ViewModel;

import com.example.traditionalwedding.models.BudgetItem;

import java.util.List;

public class BudgetViewModel extends ViewModel {

    public double calculatePlanned(List<BudgetItem> list) {
        double planned = 0;
        if (list == null) {
            return planned;
        }
        for (BudgetItem item : list) {
            planned += item.getPlannedAmount();
        }
        return planned;
    }

    public double calculateSpent(List<BudgetItem> list) {
        double spent = 0;
        if (list == null) {
            return spent;
        }
        for (BudgetItem item : list) {
            spent += item.getSpentAmount();
        }
        return spent;
    }

    public double calculateRemaining(List<BudgetItem> list) {
        return calculatePlanned(list) - calculateSpent(list);
    }
}
