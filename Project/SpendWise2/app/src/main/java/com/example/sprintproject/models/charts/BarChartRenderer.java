package com.example.sprintproject.models.charts;

import com.example.sprintproject.models.objects.Budget;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BarChartRenderer {
    public void render(BarChart barChart,
                       Map<Budget.Category, Double> spentMap,
                       Map<Budget.Category, Double> remainingMap,
                       Budget.Category[] order) {
        if (barChart == null) {
            return;
        }

        try {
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

            String[] labels =
                new String[] {"Transportation", "Food", "Entertainment", "Utilities", "Other"};
            xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));

            barChart.getAxisRight().setEnabled(false);
            barChart.getLegend().setEnabled(true);
            try {
                int textColor = barChart.getContext().getResources()
                    .getColor(com.example.sprintproject.R.color.colorTextPrimary);
                xAxis.setTextColor(textColor);
                if (barChart.getAxisLeft() != null) {
                    barChart.getAxisLeft().setTextColor(textColor);
                }
                if (barChart.getLegend() != null) {
                    barChart.getLegend().setTextColor(textColor);
                }
            } catch (Exception ignored) {
            }
        } catch (Exception ignored) {
        }

        List<BarEntry> spentEntries = new ArrayList<>();
        List<BarEntry> targetEntries = new ArrayList<>();

        for (int i = 0; i < order.length; i++) {
            Budget.Category c = order[i];
            double spent = spentMap == null ? 0.0 : spentMap.getOrDefault(c, 0.0);
            double remaining = remainingMap == null ? 0.0 : remainingMap.getOrDefault(c, 0.0);
            double target = spent + remaining;
            spentEntries.add(new BarEntry(i, (float) spent));
            targetEntries.add(new BarEntry(i, (float) target));
        }

        BarDataSet spentSet = new BarDataSet(spentEntries, "Spent");
        BarDataSet targetSet = new BarDataSet(targetEntries, "Target");
        try {
            spentSet.setColor(
                barChart.getContext().getResources()
                    .getColor(com.example.sprintproject.R.color.colorExpense));
            targetSet.setColor(
                barChart.getContext().getResources()
                    .getColor(com.example.sprintproject.R.color.colorPrimary));
            try {
                int textColor = barChart.getContext().getResources()
                    .getColor(com.example.sprintproject.R.color.colorTextPrimary);
                spentSet.setValueTextColor(textColor);
                targetSet.setValueTextColor(textColor);
            } catch (Exception ignored) {
            }
        } catch (Exception ignored) {
        }

        float groupSpace = 0.24f;
        float barSpace = 0.04f;
        float barWidth = 0.34f;

        BarData barData = new BarData(spentSet, targetSet);
        barData.setBarWidth(barWidth);
        barData.setValueTextSize(10f);
        barChart.setData(barData);

        barChart.getXAxis().setAxisMinimum(0f);
        float groupCount = order.length;
        float groupWidth = barChart.getBarData().getGroupWidth(groupSpace, barSpace);
        barChart.getXAxis().setAxisMaximum(0f + groupWidth * groupCount);
        barChart.groupBars(0f, groupSpace, barSpace);

        barChart.animateY(300);
        barChart.invalidate();
    }
}
