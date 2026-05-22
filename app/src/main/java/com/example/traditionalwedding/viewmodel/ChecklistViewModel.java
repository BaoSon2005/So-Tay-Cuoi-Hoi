package com.example.traditionalwedding.viewmodel;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.traditionalwedding.models.Task;

import java.util.List;

public class ChecklistViewModel extends ViewModel {

    private final MutableLiveData<Integer> progress = new MutableLiveData<>(0);

    public MutableLiveData<Integer> getProgress() {
        return progress;
    }

    public void calculateProgress(List<Task> list) {
        if (list == null || list.isEmpty()) {
            progress.setValue(0);
            return;
        }

        int completed = 0;
        for (Task item : list) {
            if (item.isCompleted()) {
                completed++;
            }
        }

        int percent = Math.round((completed * 100f) / list.size());
        progress.setValue(percent);
    }
}
