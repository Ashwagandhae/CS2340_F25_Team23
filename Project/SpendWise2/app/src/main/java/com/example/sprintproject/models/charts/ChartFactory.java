package com.example.sprintproject.models.charts;

public final class ChartFactory {
    private ChartFactory() {
    }

    public static PieChartRenderer getPieRenderer() {
        return new PieChartRenderer();
    }

    public static LineChartRenderer getLineRenderer() {
        return new LineChartRenderer();
    }

    public static BarChartRenderer getBarRenderer() {
        return new BarChartRenderer();
    }
}
