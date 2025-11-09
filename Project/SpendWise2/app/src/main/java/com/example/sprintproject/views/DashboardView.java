package com.example.sprintproject.views;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.viewmodels.DashboardViewModel;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class DashboardView extends Fragment {
    private DashboardViewModel viewModel;
    private Calendar currentDate;
    private ImageButton calendarBtn;
    private TextView totalBudgetText;
    private TextView[] categorySpentTexts;
    private TextView[] categoryRemainingTexts;
    private PieChart pieChart;
    private LineChart lineChart;
    private BarChart barChart;
    private Map<Budget.Category, Double> latestSpentMap = new java.util.HashMap<>();
    private Map<Budget.Category, Double> latestRemainingMap = new java.util.HashMap<>();


    public DashboardView() {
    }
    private final Budget.Category[] BAR_ORDER = new Budget.Category[] {
            Budget.Category.TRANSPORTATION,
            Budget.Category.FOOD,
            Budget.Category.ENTERTAINMENT,
            Budget.Category.UTILITIES,
            Budget.Category.OTHER
    };

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dashboard_fragment, container, false);
        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        currentDate = Calendar.getInstance();
        calendarBtn = view.findViewById(R.id.dateSelector);
        calendarBtn.setOnClickListener(v -> showDatePicker());

        totalBudgetText = view.findViewById(R.id.totalBudgetText);
        pieChart = view.findViewById(R.id.pieChart);
        lineChart = view.findViewById(R.id.lineChart);

        barChart = view.findViewById(R.id.barChart);
        setupBarChartAppearance();
        renderBudgetBarChart();

        initializeCategoryViews(view);

        viewModel.getTotalBudget().observe(getViewLifecycleOwner(),
                this::updateTotalBudget);
//        viewModel.getSpentByCategory()
//                .observe(getViewLifecycleOwner(), this::updateSpentByCategory);
//        viewModel.getRemainingByCategory()
//                .observe(getViewLifecycleOwner(), this::updateRemainingByCategory);

        viewModel.getSpentByCategory().observe(getViewLifecycleOwner(), map -> {
            latestSpentMap = (map == null) ? new java.util.HashMap<>() : map;
            updateSpentByCategory(latestSpentMap);    // your existing labels
            renderBudgetBarChart();
        });

        viewModel.getRemainingByCategory().observe(getViewLifecycleOwner(), map -> {
            latestRemainingMap = (map == null) ? new java.util.HashMap<>() : map;
            updateRemainingByCategory(latestRemainingMap); // your existing labels
            renderBudgetBarChart();
        });

        viewModel.getPieData().observe(getViewLifecycleOwner(), this::renderPieChart);
        viewModel.getSpendingByDay().observe(getViewLifecycleOwner(), this::renderLineChart);

        viewModel.loadDashboardData();

        //DashboardViewModel viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        Button logOutButton = view.findViewById(R.id.logOutButton);

        viewModel.getLogoutEvent().observe(getViewLifecycleOwner(), loggedOut -> {
            if (Boolean.TRUE.equals(loggedOut)) {
                Intent intent = new Intent(requireActivity(), LoginView.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            }
        });

        logOutButton.setOnClickListener(v -> viewModel.logout());
    }

    private void renderPieChart(java.util.Map<String, Double> map) {
        if (map == null || map.isEmpty()) {
            pieChart.clear();
            return;
        }
        java.util.List<PieEntry> entries = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, Double> e : map.entrySet()) {
            entries.add(new PieEntry(e.getValue().floatValue(), e.getKey()));
        }
        PieDataSet set = new PieDataSet(entries, "Spend by Category");
        set.setColors(ColorTemplate.MATERIAL_COLORS);
        set.setValueTextSize(12f);
        PieData data = new PieData(set);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Category Spend");
        pieChart.animateY(300);
        pieChart.invalidate();
    }

    private void renderLineChart(java.util.Map<Long, Double> dayMap) {
        if (dayMap == null || dayMap.isEmpty()) {
            lineChart.clear();
            return;
        }
        java.util.List<Entry> entries = new java.util.ArrayList<>();
        // sort keys (day timestamps) ascending
        java.util.List<Long> days = new java.util.ArrayList<>(dayMap.keySet());
        java.util.Collections.sort(days);
        int i = 0;
        for (Long d : days) {
            // x value: index (0..n-1), y value: amount
            entries.add(new Entry(i++, dayMap.get(d).floatValue()));
        }
        LineDataSet ds = new LineDataSet(entries, "Spending (last 30 days)");
        ds.setColor(getResources().getColor(R.color.colorPrimary));
        ds.setValueTextSize(10f);
        LineData ld = new LineData(ds);
        lineChart.setData(ld);
        lineChart.getDescription().setEnabled(false);
        lineChart.animateX(300);
        lineChart.invalidate();
    }
    private void setupBarChartAppearance() {
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBarShadow(false);
        barChart.setPinchZoom(false);
        barChart.setScaleEnabled(false);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setCenterAxisLabels(true);
        xAxis.setAxisMinimum(0f);

        String[] labels = new String[] {
                "Transportation", "Food", "Entertainment", "Utilities", "Other"
        };
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));

        barChart.getAxisRight().setEnabled(false);
        barChart.getLegend().setEnabled(true);
    }

    /**
     * Grouped bars: Spent vs Target for each category.
     * Target is computed as Spent + Remaining (no ViewModel changes needed).
     * Always renders all 5 categories (defaults to 0 if missing).
     */
    private void renderBudgetBarChart() {
        java.util.List<BarEntry> spentEntries = new java.util.ArrayList<>();
        java.util.List<BarEntry> targetEntries = new java.util.ArrayList<>();

        for (int i = 0; i < BAR_ORDER.length; i++) {
            Budget.Category c = BAR_ORDER[i];
            double spent = latestSpentMap.getOrDefault(c, 0.0);
            double remaining = latestRemainingMap.getOrDefault(c, 0.0);
            double target = spent + remaining;

            spentEntries.add(new BarEntry(i, (float) spent));
            targetEntries.add(new BarEntry(i, (float) target));
        }

        BarDataSet spentSet = new BarDataSet(spentEntries, "Spent");
        BarDataSet targetSet = new BarDataSet(targetEntries, "Target");

        // Optional theme colors:
        spentSet.setColor(getResources().getColor(R.color.colorExpense));
        targetSet.setColor(getResources().getColor(R.color.colorPrimary));

        float groupSpace = 0.24f;
        float barSpace   = 0.04f;
        float barWidth   = 0.34f;

        BarData barData = new BarData(spentSet, targetSet);
        barData.setBarWidth(barWidth);
        barData.setValueTextSize(10f);
        barChart.setData(barData);

        barChart.getXAxis().setAxisMinimum(0f);
        float groupCount = BAR_ORDER.length;
        float groupWidth = barChart.getBarData().getGroupWidth(groupSpace, barSpace);
        barChart.getXAxis().setAxisMaximum(0f + groupWidth * groupCount);
        barChart.groupBars(0f, groupSpace, barSpace);

        barChart.animateY(300);
        barChart.invalidate();
    }


    private void initializeCategoryViews(View view) {

        categorySpentTexts = new TextView[] {
                view.findViewById(R.id.foodSpentText),
                view.findViewById(R.id.transportationSpentText),
                view.findViewById(R.id.entertainmentSpentText),
                view.findViewById(R.id.utilitiesSpentText),
                view.findViewById(R.id.otherSpentText)
        };

        categoryRemainingTexts = new TextView[] {
                view.findViewById(R.id.foodRemainingText),
                view.findViewById(R.id.transportationRemainingText),
                view.findViewById(R.id.entertainmentRemainingText),
                view.findViewById(R.id.utilitiesRemainingText),
                view.findViewById(R.id.otherRemainingText)
        };
    }

    private void updateTotalBudget(Double total) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        totalBudgetText.setText(format.format(total));
    }

    private void updateSpentByCategory(Map<Budget.Category, Double> spentMap) {
        Budget.Category[] categories = Budget.Category.values();
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);

        for (int i = 0; i < categories.length; i++) {
            Double spent = spentMap.get(categories[i]);
            if (spent != null && categorySpentTexts[i] != null) {
                String spentText = format.format(spent);
                categorySpentTexts[i].setText(spentText);

                if (spent > 0) {
                    categorySpentTexts[i].setTextColor(
                            getResources().getColor(R.color.colorExpense));
                }
            }
        }
    }

    private void updateRemainingByCategory(Map<Budget.Category, Double> remainingMap) {
        Budget.Category[] categories = Budget.Category.values();
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);

        for (int i = 0; i < categories.length; i++) {
            Double remaining = remainingMap.get(categories[i]);
            if (remaining != null && categoryRemainingTexts[i] != null) {
                String remainingText = format.format(remaining);
                categoryRemainingTexts[i].setText(remainingText);

                if (remaining < 0) {
                    categoryRemainingTexts[i].setTextColor(
                            getResources().getColor(R.color.colorNegative));
                } else {
                    categoryRemainingTexts[i].setTextColor(
                            getResources().getColor(R.color.colorPositive));
                }
            }
        }
    }

    private void showDatePicker() {
        int year = currentDate.get(Calendar.YEAR);
        int month = currentDate.get(Calendar.MONTH);
        int day = currentDate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int selectedYear,
                                          int selectedMonth, int selectedDay) {
                        currentDate.set(Calendar.YEAR, selectedYear);
                        currentDate.set(Calendar.MONTH, selectedMonth);
                        currentDate.set(Calendar.DAY_OF_MONTH, selectedDay);

                        Date selectedDate = currentDate.getTime();
                        viewModel.setDate(selectedDate);
                    }
                },
                year,
                month,
                day);

        datePickerDialog.show();
    }
}