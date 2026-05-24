package com.example.traditionalwedding.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.traditionalwedding.activities.MainActivity;
import com.example.traditionalwedding.adapters.GuestAdapter;
import com.example.traditionalwedding.databinding.FragmentGuestsBinding;
import com.example.traditionalwedding.models.Guest;
import com.example.traditionalwedding.network.ApiModels;
import com.example.traditionalwedding.network.WeddingRepository;
import com.example.traditionalwedding.utils.LocalDataStore;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class GuestsFragment extends Fragment {

    private FragmentGuestsBinding binding;
    private final List<Guest> allGuests = new ArrayList<>();
    private GuestAdapter adapter;
    private WeddingRepository repository;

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
        repository = WeddingRepository.getInstance();
        setupGuests();
        setupRecyclerView();
        binding.btnSettings.setOnClickListener(v -> {
            if (requireActivity() instanceof MainActivity) {
                ((MainActivity) requireActivity()).openSettings();
            }
        });
        binding.btnAddGuest.setOnClickListener(v -> showAddGuestDialog());
        binding.btnExportGuests.setOnClickListener(v -> exportGuestsCsv());
        updateGuestsUi();
    }

    private void setupGuests() {
        allGuests.clear();
        allGuests.addAll(LocalDataStore.loadGuests(requireContext()));
    }

    private void setupRecyclerView() {
        adapter = new GuestAdapter(new GuestAdapter.OnGuestInteractionListener() {
            @Override
            public void onGuestClicked(int position) {
                toggleGuestConfirmation(position);
            }

            @Override
            public void onGuestLongClicked(int position) {
                confirmDeleteGuest(position);
            }
        });
        binding.rvGuests.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvGuests.setAdapter(adapter);
    }

    private void showAddGuestDialog() {
        LinearLayout form = new LinearLayout(requireContext());
        form.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(20);
        form.setPadding(padding, padding / 2, padding, 0);

        EditText nameInput = createInput("Họ và tên khách mời", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText phoneInput = createInput("Số điện thoại", InputType.TYPE_CLASS_PHONE);
        EditText countInput = createInput("Số người đi cùng", InputType.TYPE_CLASS_NUMBER);
        countInput.setText("1");
        CheckBox confirmedInput = new CheckBox(requireContext());
        confirmedInput.setText("Đã xác nhận tham dự");
        confirmedInput.setTextSize(14f);

        form.addView(nameInput);
        form.addView(phoneInput);
        form.addView(countInput);
        form.addView(confirmedInput);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Thêm khách mời")
                .setView(form)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    String phone = phoneInput.getText().toString().trim();
                    int count = parseGuestCount(countInput.getText().toString());
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Vui lòng nhập tên khách mời", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    allGuests.add(new Guest(name, phone, count, confirmedInput.isChecked()));
                    persistGuests();
                    updateGuestsUi();
                })
                .show();
    }

    private EditText createInput(String hint, int inputType) {
        EditText input = new EditText(requireContext());
        input.setHint(hint);
        input.setSingleLine(true);
        input.setInputType(inputType);
        input.setLayoutParams(createInputParams());
        return input;
    }

    private LinearLayout.LayoutParams createInputParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp(8));
        return params;
    }

    private int parseGuestCount(String value) {
        try {
            return Math.max(1, Integer.parseInt(value.trim()));
        } catch (NumberFormatException exception) {
            return 1;
        }
    }

    private void toggleGuestConfirmation(int position) {
        if (position < 0 || position >= allGuests.size()) {
            return;
        }
        Guest guest = allGuests.get(position);
        boolean confirmed = !guest.isConfirmed();
        allGuests.set(position, guest.withConfirmed(confirmed));
        persistGuests();
        updateGuestsUi();
        Toast.makeText(
                requireContext(),
                confirmed ? "Đã đánh dấu khách mời tham dự" : "Đã chuyển về trạng thái chờ phản hồi",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void confirmDeleteGuest(int position) {
        if (position < 0 || position >= allGuests.size()) {
            return;
        }
        Guest guest = allGuests.get(position);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xóa khách mời")
                .setMessage("Bạn muốn xóa " + guest.getName() + " khỏi danh sách?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    allGuests.remove(position);
                    persistGuests();
                    updateGuestsUi();
                })
                .show();
    }

    private void updateGuestsUi() {
        if (binding == null || adapter == null) {
            return;
        }
        adapter.submitList(allGuests);
        binding.tvEmptyGuests.setVisibility(allGuests.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvGuests.setVisibility(allGuests.isEmpty() ? View.GONE : View.VISIBLE);
        binding.tvGuestSummary.setText(buildSummary());
    }

    private String buildSummary() {
        if (allGuests.isEmpty()) {
            return "Danh sách đang trống, sẵn sàng để thêm khách mời đầu tiên.";
        }

        int totalPeople = 0;
        int confirmed = 0;
        for (Guest guest : allGuests) {
            totalPeople += guest.getGuestCount();
            if (guest.isConfirmed()) {
                confirmed++;
            }
        }
        return allGuests.size() + " khách mời, " + totalPeople + " người dự kiến, " + confirmed + " đã xác nhận";
    }

    private void persistGuests() {
        LocalDataStore.saveGuests(requireContext(), allGuests);
        syncGuests();
    }

    private void syncGuests() {
        if (repository == null) {
            return;
        }
        repository.syncGuests(requireContext(), allGuests, new WeddingRepository.RepositoryCallback<ApiModels.SimpleResponse>() {
            @Override
            public void onSuccess(ApiModels.SimpleResponse data) {
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    private void exportGuestsCsv() {
        if (allGuests.isEmpty()) {
            Toast.makeText(requireContext(), "Chưa có khách mời để xuất file", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File exportDir = new File(requireContext().getCacheDir(), "exports");
            if (!exportDir.exists() && !exportDir.mkdirs()) {
                Toast.makeText(requireContext(), "Không tạo được thư mục xuất file", Toast.LENGTH_SHORT).show();
                return;
            }
            File csvFile = new File(exportDir, "khach_moi.csv");
            StringBuilder builder = new StringBuilder();
            builder.append('\uFEFF');
            builder.append("Tên,Số điện thoại,Số người,Trạng thái\n");
            for (Guest guest : allGuests) {
                builder.append(csv(guest.getName())).append(',')
                        .append(csv(guest.getPhone())).append(',')
                        .append(guest.getGuestCount()).append(',')
                        .append(csv(guest.isConfirmed() ? "Đã xác nhận" : "Chờ phản hồi"))
                        .append('\n');
            }
            try (FileOutputStream outputStream = new FileOutputStream(csvFile)) {
                outputStream.write(builder.toString().getBytes(StandardCharsets.UTF_8));
            }
            Uri uri = FileProvider.getUriForFile(
                    requireContext(),
                    "com.example.traditionalwedding.fileprovider",
                    csvFile
            );
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/csv");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Xuất danh sách khách mời"));
        } catch (Exception exception) {
            Toast.makeText(requireContext(), "Xuất file thất bại: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String csv(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        binding.rvGuests.setAdapter(null);
        adapter = null;
        binding = null;
        super.onDestroyView();
    }
}
