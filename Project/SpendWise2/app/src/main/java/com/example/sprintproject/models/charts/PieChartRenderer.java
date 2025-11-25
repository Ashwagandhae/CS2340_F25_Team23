package com.example.sprintproject.models.charts;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PieChartRenderer {
    public void render(PieChart pieChart, Map<String, Double> map) {
        if (pieChart == null) {
            return;
        }
        if (map == null || map.isEmpty()) {
            pieChart.clear();
            return;
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Double> e : map.entrySet()) {
            entries.add(new PieEntry(e.getValue().floatValue(), e.getKey()));
        }

        PieDataSet set = new PieDataSet(entries, "Spend by Category");
        set.setColors(ColorTemplate.MATERIAL_COLORS);
        set.setValueTextSize(12f);
        PieData data = new PieData(set);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Category Spend");
        try {
            int textColor = pieChart.getContext().getResources()
                .getColor(com.example.sprintproject.R.color.colorTextPrimary);
            set.setValueTextColor(textColor);
            pieChart.setEntryLabelColor(textColor);
            pieChart.setCenterTextColor(textColor);
            if (pieChart.getLegend() != null) {
                pieChart.getLegend().setTextColor(textColor);
            }
        } catch (Exception ignored) {
        }

        pieChart.animateY(300);
        pieChart.invalidate();
    }
}
