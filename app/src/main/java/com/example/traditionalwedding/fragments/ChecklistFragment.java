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
import com.example.traditionalwedding.activities.MainActivity;
import com.example.traditionalwedding.adapters.ChecklistAdapter;
import com.example.traditionalwedding.databinding.FragmentChecklistBinding;
import com.example.traditionalwedding.models.Task;
import com.example.traditionalwedding.network.ApiModels;
import com.example.traditionalwedding.network.WeddingRepository;
import com.example.traditionalwedding.utils.LocalDataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ChecklistFragment extends Fragment {

    private FragmentChecklistBinding binding;
    private final List<Task> tasks = new ArrayList<>();
    private ChecklistAdapter adapter;
    private WeddingRepository repository;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentChecklistBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = WeddingRepository.getInstance();
        binding.btnSettings.setOnClickListener(v -> {
            if (requireActivity() instanceof MainActivity) {
                ((MainActivity) requireActivity()).openSettings();
            }
        });
        setupChecklist();
        updateProgress();
    }

    private void setupChecklist() {
        tasks.clear();

        tasks.add(new Task("Sính lễ", "Chuẩn bị trầu cau", "Tráp chính cho lễ ăn hỏi", R.drawable.ic_gift_24, false));
        tasks.add(new Task("Sính lễ", "Đặt tráp rượu thuốc", "Chốt mẫu tráp theo phong tục miền Bắc", R.drawable.ic_gift_24, false));
        tasks.add(new Task("Sính lễ", "Chọn chè, bánh cốm, hạt sen", "Kiểm tra đủ số lượng theo ngày giờ đã định", R.drawable.ic_gift_24, false));
        tasks.add(new Task("Sính lễ", "Chuẩn bị phong bao lễ đen", "Ghi rõ người giữ lễ và số tiền dự kiến", R.drawable.ic_gift_24, false));

        tasks.add(new Task("Di chuyển", "Thuê xe rước dâu", "Xe hoa và xe họ nhà trai", R.drawable.ic_car_24, false));
        tasks.add(new Task("Di chuyển", "Lên lịch xuất phát", "Tính giờ đẹp, đường đi và điểm đón", R.drawable.ic_car_24, false));
        tasks.add(new Task("Di chuyển", "Phân công người dẫn đoàn", "Đảm bảo nhà trai đến đúng giờ", R.drawable.ic_car_24, false));

        tasks.add(new Task("Đội hình bê tráp", "Lên danh sách đội bê tráp", "Chọn đủ số lượng nam bê tráp", R.drawable.ic_people_24, false));
        tasks.add(new Task("Đội hình bê tráp", "Chốt trang phục áo dài đỏ", "Đồng bộ màu với nhà gái", R.drawable.ic_people_24, false));
        tasks.add(new Task("Đội hình bê tráp", "Chuẩn bị lì xì trao duyên", "Phân sẵn từng phong bao", R.drawable.ic_people_24, false));

        tasks.add(new Task("Tiệc cưới", "Chốt thực đơn nhà hàng", "Kiểm tra món chính, đồ uống và bàn dự phòng", R.drawable.ic_food_24, false));

        applySavedProgress();

        adapter = new ChecklistAdapter(tasks, () -> {
            LocalDataStore.saveCompletedTaskKeys(requireContext(), tasks);
            syncChecklist();
            updateProgress();
        });
        binding.rvChecklist.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvChecklist.setAdapter(adapter);
    }

    private void applySavedProgress() {
        Set<String> completedKeys = LocalDataStore.loadCompletedTaskKeys(requireContext());
        for (Task task : tasks) {
            task.setCompleted(completedKeys.contains(LocalDataStore.taskKey(task)));
        }
    }

    private void updateProgress() {
        if (binding == null || tasks.isEmpty()) {
            return;
        }

        int completedTasks = 0;
        for (Task item : tasks) {
            if (item.isCompleted()) {
                completedTasks++;
            }
        }

        int percent = Math.round((completedTasks * 100f) / tasks.size());
        binding.progressChecklist.setProgress(percent);
        binding.tvProgressPercent.setText(percent + "%");
        binding.tvProgressMessage.setText(buildProgressMessage(percent, completedTasks, tasks.size()));
    }

    private String buildProgressMessage(int percent, int completed, int total) {
        if (percent == 0) {
            return "Chưa có công việc nào hoàn thành. Hãy bắt đầu từ các việc quan trọng của nhà trai.";
        }
        if (percent >= 80) {
            return "Rất tốt! " + completed + "/" + total + " việc đã xong, nhà trai gần như sẵn sàng.";
        }
        if (percent >= 45) {
            return "Bạn đang theo đúng tiến độ. Tiếp tục hoàn thiện các đầu việc còn lại.";
        }
        return "Đã hoàn thành " + completed + "/" + total + " việc. Nên ưu tiên sính lễ và di chuyển trước.";
    }

    private void syncChecklist() {
        repository.syncChecklist(requireContext(), tasks, new WeddingRepository.RepositoryCallback<ApiModels.SimpleResponse>() {
            @Override
            public void onSuccess(ApiModels.SimpleResponse data) {
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    @Override
    public void onDestroyView() {
        binding.rvChecklist.setAdapter(null);
        adapter = null;
        binding = null;
        super.onDestroyView();
    }
}
