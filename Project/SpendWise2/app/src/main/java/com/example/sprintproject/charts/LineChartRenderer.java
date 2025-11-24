package com.example.sprintproject.charts;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class LineChartRenderer {
    public void render(LineChart lineChart, Map<Long, Double> dayMap) {
        if (lineChart == null) {
            return;
        }
        if (dayMap == null || dayMap.isEmpty()) {
            lineChart.clear();
            return;
        }

        List<Entry> entries = new ArrayList<>();
        List<Long> days = new ArrayList<>(dayMap.keySet());
        Collections.sort(days);
        int i = 0;
        for (Long d : days) {
            entries.add(new Entry(i++, dayMap.get(d).floatValue()));
        }

        LineDataSet ds = new LineDataSet(entries, "Spending (last 30 days)");
        try {
            ds.setColor(lineChart.getContext().getResources()
                    .getColor(com.example.sprintproject.R.color.colorPrimary));
        } catch (Exception ignored) {
        }
        ds.setValueTextSize(10f);
        try {
            int textColor = lineChart.getContext().getResources()
                    .getColor(com.example.sprintproject.R.color.colorTextPrimary);
            ds.setValueTextColor(textColor);
            if (lineChart.getXAxis() != null) {
                lineChart.getXAxis().setTextColor(textColor);
            }
            if (lineChart.getAxisLeft() != null) {
                lineChart.getAxisLeft().setTextColor(textColor);
            }
            if (lineChart.getLegend() != null) {
                lineChart.getLegend().setTextColor(textColor);
            }
        } catch (Exception ignored) {
        }

        LineData ld = new LineData(ds);
        lineChart.setData(ld);
        lineChart.getDescription().setEnabled(false);
        lineChart.animateX(300);
        lineChart.invalidate();
    }
}
