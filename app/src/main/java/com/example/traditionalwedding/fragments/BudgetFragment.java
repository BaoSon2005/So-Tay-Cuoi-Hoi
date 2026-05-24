package com.example.traditionalwedding.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.traditionalwedding.R;
import com.example.traditionalwedding.activities.MainActivity;
import com.example.traditionalwedding.adapters.BudgetAdapter;
import com.example.traditionalwedding.databinding.FragmentBudgetBinding;
import com.example.traditionalwedding.models.BudgetItem;
import com.example.traditionalwedding.network.ApiModels;
import com.example.traditionalwedding.network.WeddingRepository;
import com.example.traditionalwedding.utils.LocalDataStore;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BudgetFragment extends Fragment {

    private FragmentBudgetBinding binding;
    private final List<BudgetItem> budgetItems = new ArrayList<>();
    private DecimalFormat moneyFormat;
    private BudgetAdapter adapter;
    private WeddingRepository repository;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentBudgetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = WeddingRepository.getInstance();
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator('.');
        moneyFormat = new DecimalFormat("#,###", symbols);

        binding.btnSettings.setOnClickListener(v -> {
            if (requireActivity() instanceof MainActivity) {
                ((MainActivity) requireActivity()).openSettings();
            }
        });
        setupBudgetData();
        setupBudgetList();
        setupChart();
        setupOverview();
        binding.btnAddBudget.setOnClickListener(v -> showAddBudgetDialog());
    }

    private void setupBudgetData() {
        budgetItems.clear();
        budgetItems.addAll(LocalDataStore.loadBudgetItems(requireContext()));
    }

    private void setupBudgetList() {
        adapter = new BudgetAdapter(budgetItems, this::confirmDeleteBudgetItem);
        binding.rvBudget.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBudget.setAdapter(adapter);
    }

    private void showAddBudgetDialog() {
        LinearLayout form = new LinearLayout(requireContext());
        form.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(20);
        form.setPadding(padding, padding / 2, padding, 0);

        EditText categoryInput = createInput("Hạng mục chi phí", "Ví dụ: Tráp sính lễ");
        EditText noteInput = createInput("Ghi chú", "Ví dụ: Trầu cau, chè thuốc");
        EditText plannedInput = createMoneyInput("Ngân sách dự kiến");
        EditText spentInput = createMoneyInput("Thực tế đã chi");

        form.addView(categoryInput);
        form.addView(noteInput);
        form.addView(plannedInput);
        form.addView(spentInput);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Thêm chi phí")
                .setView(form)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String category = categoryInput.getText().toString().trim();
                    String note = noteInput.getText().toString().trim();
                    double planned = parseMoney(plannedInput.getText().toString());
                    double spent = parseMoney(spentInput.getText().toString());

                    if (category.isEmpty()) {
                        Toast.makeText(requireContext(), "Vui lòng nhập hạng mục chi phí", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    addBudgetItem(category, note, planned, spent);
                })
                .show();
    }

    private EditText createInput(String hint, String example) {
        EditText input = new EditText(requireContext());
        input.setHint(hint);
        input.setSingleLine(true);
        input.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        input.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setContentDescription(example);
        input.setLayoutParams(createInputParams());
        return input;
    }

    private EditText createMoneyInput(String hint) {
        EditText input = createInput(hint, hint);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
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

    private void addBudgetItem(String category, String note, double planned, double spent) {
        BudgetItem item = new BudgetItem(
                category,
                note.isEmpty() ? "Chưa có ghi chú" : note,
                planned,
                spent,
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date()),
                "Chưa ghi nhận",
                pickIcon(category),
                pickColor(budgetItems.size())
        );
        budgetItems.add(item);
        persistBudgetItems();
        adapter.notifyDataSetChanged();
        setupChart();
        setupOverview();
    }

    private void confirmDeleteBudgetItem(int position) {
        if (position < 0 || position >= budgetItems.size()) {
            return;
        }
        BudgetItem item = budgetItems.get(position);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xóa khoản chi")
                .setMessage("Bạn muốn xóa khoản “" + item.getCategory() + "” khỏi ngân sách?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    budgetItems.remove(position);
                    persistBudgetItems();
                    adapter.notifyDataSetChanged();
                    setupChart();
                    setupOverview();
                })
                .show();
    }

    private int pickIcon(String category) {
        String normalized = category.toLowerCase(Locale.ROOT);
        if (normalized.contains("tiệc") || normalized.contains("cỗ") || normalized.contains("nhà hàng")) {
            return R.drawable.ic_food_24;
        }
        if (normalized.contains("trang phục") || normalized.contains("vest") || normalized.contains("áo")) {
            return R.drawable.ic_shirt_24;
        }
        if (normalized.contains("quay") || normalized.contains("chụp") || normalized.contains("ảnh")) {
            return R.drawable.ic_video_24;
        }
        return R.drawable.ic_gift_24;
    }

    private int pickColor(int index) {
        int[] palette = new int[]{
                ContextCompat.getColor(requireContext(), R.color.primary_red),
                ContextCompat.getColor(requireContext(), R.color.chart_yellow),
                ContextCompat.getColor(requireContext(), R.color.chart_green),
                ContextCompat.getColor(requireContext(), R.color.gold)
        };
        return palette[index % palette.length];
    }

    private void setupChart() {
        if (budgetItems.isEmpty() || calculateChartTotal() <= 0) {
            binding.cardChart.setVisibility(View.VISIBLE);
            binding.pieChart.clear();
            binding.pieChart.setNoDataText("0 đ");
            binding.pieChart.setNoDataTextColor(ContextCompat.getColor(requireContext(), R.color.primary_red));
            binding.pieChart.getDescription().setEnabled(false);
            binding.pieChart.getLegend().setEnabled(false);
            return;
        }

        binding.cardChart.setVisibility(View.VISIBLE);
        ArrayList<PieEntry> entries = new ArrayList<>();
        ArrayList<Integer> colors = new ArrayList<>();

        double chartTotal = calculateChartTotal();
        BudgetItem largestItem = budgetItems.get(0);
        double largestValue = chartValue(largestItem);

        for (BudgetItem item : budgetItems) {
            double value = chartValue(item);
            if (value <= 0) {
                continue;
            }
            float percent = (float) ((value * 100f) / chartTotal);
            entries.add(new PieEntry(percent, item.getCategory()));
            colors.add(item.getColor());
            if (value > largestValue) {
                largestValue = value;
                largestItem = item;
            }
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setDrawValues(false);
        dataSet.setSliceSpace(2f);
        dataSet.setSelectionShift(4f);

        PieData data = new PieData(dataSet);
        binding.pieChart.setData(data);
        binding.pieChart.setUsePercentValues(false);
        binding.pieChart.setDrawEntryLabels(false);
        binding.pieChart.setHoleRadius(62f);
        binding.pieChart.setTransparentCircleRadius(66f);
        binding.pieChart.setTransparentCircleColor(Color.TRANSPARENT);
        binding.pieChart.setCenterTextColor(ContextCompat.getColor(requireContext(), R.color.primary_red));
        binding.pieChart.setCenterTextSize(11f);
        binding.pieChart.setCenterText(Math.round(largestValue * 100f / chartTotal) + "%\n" + largestItem.getCategory());
        binding.pieChart.getDescription().setEnabled(false);
        binding.pieChart.setRotationEnabled(false);
        binding.pieChart.setHighlightPerTapEnabled(true);

        Legend legend = binding.pieChart.getLegend();
        legend.setEnabled(true);
        legend.setTextSize(9f);
        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);

        binding.pieChart.invalidate();
    }

    private void setupOverview() {
        double planned = calculatePlannedTotal();
        double spent = calculateSpentTotal();
        double remaining = planned - spent;
        int spentPercent = planned == 0 ? 0 : Math.round((float) (spent * 100f / planned));

        binding.tvBudgetPlanned.setText(formatMoney(planned));
        binding.tvBudgetSpent.setText(formatMoney(spent));
        binding.progressPlanned.setProgress(planned > 0 ? 100 : 0);
        binding.progressSpent.setProgress(Math.min(spentPercent, 100));
        binding.tvBudgetEmpty.setVisibility(budgetItems.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvBudget.setVisibility(budgetItems.isEmpty() ? View.GONE : View.VISIBLE);

        if (budgetItems.isEmpty()) {
            binding.tvBudgetStatus.setText("Chưa có khoản chi nào. Hãy thêm chi phí đầu tiên để theo dõi ngân sách.");
            binding.tvBudgetStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        } else if (remaining >= 0) {
            binding.tvBudgetStatus.setText("Bạn đang chi tiêu trong mức an toàn. Còn lại " + formatMoney(remaining) + ".");
            binding.tvBudgetStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.safe_blue));
        } else {
            binding.tvBudgetStatus.setText("Ngân sách đã vượt " + formatMoney(Math.abs(remaining)) + ". Cần rà soát lại các khoản chi.");
            binding.tvBudgetStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_red));
        }
    }

    private void persistBudgetItems() {
        LocalDataStore.saveBudgetItems(requireContext(), budgetItems);
        syncBudget();
    }

    private void syncBudget() {
        if (repository == null) {
            return;
        }
        repository.syncBudget(requireContext(), budgetItems, new WeddingRepository.RepositoryCallback<ApiModels.SimpleResponse>() {
            @Override
            public void onSuccess(ApiModels.SimpleResponse data) {
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    private double calculatePlannedTotal() {
        double total = 0;
        for (BudgetItem item : budgetItems) {
            total += item.getPlannedAmount();
        }
        return total;
    }

    private double calculateSpentTotal() {
        double total = 0;
        for (BudgetItem item : budgetItems) {
            total += item.getSpentAmount();
        }
        return total;
    }

    private double calculateChartTotal() {
        double total = 0;
        for (BudgetItem item : budgetItems) {
            total += chartValue(item);
        }
        return total;
    }

    private double chartValue(BudgetItem item) {
        return item.getPlannedAmount() > 0 ? item.getPlannedAmount() : item.getSpentAmount();
    }

    private double parseMoney(String value) {
        String digits = value == null ? "" : value.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return 0;
        }
        return Double.parseDouble(digits);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private String formatMoney(double amount) {
        return moneyFormat.format(Math.round(amount)) + " đ";
    }

    @Override
    public void onDestroyView() {
        binding.rvBudget.setAdapter(null);
        binding.pieChart.clear();
        adapter = null;
        binding = null;
        super.onDestroyView();
    }
}
