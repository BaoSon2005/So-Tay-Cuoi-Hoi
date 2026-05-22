package com.example.traditionalwedding.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.traditionalwedding.R;
import com.example.traditionalwedding.adapters.BudgetAdapter;
import com.example.traditionalwedding.databinding.FragmentBudgetBinding;
import com.example.traditionalwedding.models.BudgetItem;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BudgetFragment extends Fragment {

    private FragmentBudgetBinding binding;
    private final List<BudgetItem> budgetItems = new ArrayList<>();
    private DecimalFormat moneyFormat;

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
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator('.');
        moneyFormat = new DecimalFormat("#,###", symbols);

        setupBudgetData();
        setupChart();
        setupOverview();
        setupBudgetList();
    }

    private void setupBudgetData() {
        budgetItems.clear();
        budgetItems.add(new BudgetItem(
                "Tiệc cưới nhà hàng",
                "Đặt cọc 45 bàn tiệc",
                310_000_000,
                250_000_000,
                "15/05/2026",
                "Chuyển khoản",
                R.drawable.ic_food_24,
                ContextCompat.getColor(requireContext(), R.color.primary_red)
        ));
        budgetItems.add(new BudgetItem(
                "Trang phục chú rể & vest",
                "Vest chú rể, áo dài bê tráp",
                60_000_000,
                35_000_000,
                "18/05/2026",
                "Tiền mặt",
                R.drawable.ic_shirt_24,
                ContextCompat.getColor(requireContext(), R.color.chart_yellow)
        ));
        budgetItems.add(new BudgetItem(
                "Quay phim phóng sự cưới",
                "Gói quay ngày ăn hỏi và ngày cưới",
                45_000_000,
                20_000_000,
                "05/10/2026",
                "Chuyển khoản",
                R.drawable.ic_video_24,
                ContextCompat.getColor(requireContext(), R.color.chart_green)
        ));
        budgetItems.add(new BudgetItem(
                "Sính lễ ăn hỏi",
                "Trầu cau, chè thuốc, rượu và lễ đen",
                85_000_000,
                45_000_000,
                "20/06/2026",
                "Tiền mặt",
                R.drawable.ic_gift_24,
                ContextCompat.getColor(requireContext(), R.color.gold)
        ));
    }

    private void setupChart() {
        ArrayList<PieEntry> entries = new ArrayList<>();
        ArrayList<Integer> colors = new ArrayList<>();

        double totalPlanned = calculatePlannedTotal();
        BudgetItem largestItem = budgetItems.get(0);

        for (BudgetItem item : budgetItems) {
            float percent = totalPlanned == 0 ? 0f : (float) ((item.getPlannedAmount() * 100f) / totalPlanned);
            entries.add(new PieEntry(percent, item.getCategory().replace(" nhà hàng", "")));
            colors.add(item.getColor());
            if (item.getPlannedAmount() > largestItem.getPlannedAmount()) {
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
        binding.pieChart.setCenterText(Math.round(largestItem.getPlannedAmount() * 100f / totalPlanned) + "%\nTiệc cưới");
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
        binding.progressSpent.setProgress(Math.min(spentPercent, 100));

        if (remaining >= 0) {
            binding.tvBudgetStatus.setText("Bạn đang chi tiêu trong mức an toàn. Còn lại " + formatMoney(remaining) + ".");
            binding.tvBudgetStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.safe_blue));
        } else {
            binding.tvBudgetStatus.setText("Ngân sách đã vượt " + formatMoney(Math.abs(remaining)) + ". Cần rà soát lại các khoản chi.");
            binding.tvBudgetStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_red));
        }
    }

    private void setupBudgetList() {
        BudgetAdapter adapter = new BudgetAdapter(budgetItems);
        binding.rvBudget.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBudget.setAdapter(adapter);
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

    private String formatMoney(double amount) {
        return moneyFormat.format(Math.round(amount)) + " đ";
    }

    @Override
    public void onDestroyView() {
        binding.rvBudget.setAdapter(null);
        binding.pieChart.clear();
        binding = null;
        super.onDestroyView();
    }
}
