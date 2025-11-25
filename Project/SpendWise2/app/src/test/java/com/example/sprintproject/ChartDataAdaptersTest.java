package com.example.sprintproject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

import com.example.sprintproject.models.objects.Budget;
import com.example.sprintproject.models.objects.Expense;

public class ChartDataAdaptersTest {
    private static Date utc(int y, int m0, int d, int h, int min) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.set(Calendar.YEAR, y);
        c.set(Calendar.MONTH, m0); // 0-based
        c.set(Calendar.DAY_OF_MONTH, d);
        c.set(Calendar.HOUR_OF_DAY, h);
        c.set(Calendar.MINUTE, min);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    /**
     * Filter to last 30 days ending at endDate (inclusive). Omit future and >30 days old.
     */
    private static List<Expense> windowLast30Days(List<Expense> expenses, Date endDate) {
        if (expenses == null || endDate == null) {
            return Collections.emptyList();
        }
        long end = endDate.getTime();
        long start = end - 30L * 24 * 60 * 60 * 1000;
        List<Expense> out = new ArrayList<>();
        for (Expense e : expenses) {
            if (e == null || e.getDate() == null || e.getAmount() == null) {
                continue;
            }
            long t = e.getDate().getTime();
            if (t < start || t > end) {
                continue;
            }
            out.add(e);
        }
        return out;
    }

    /**
     * Pie-style aggregation: category label (enum name) -> sum.
     */
    private static Map<String, Double> aggregatePieByCategory(List<Expense> inWindow) {
        Map<String, Double> m = new HashMap<>();
        for (Expense e : inWindow) {
            String key = (e.getCategory() == null) ? "OTHER" : e.getCategory().name();
            m.put(key, m.getOrDefault(key, 0.0) + e.getAmount());
        }
        return m;
    }

    /**
     * Line-style aggregation: midnight-UTC bucket (ms) -> sum for that day.
     */
    private static Map<Long, Double> aggregateLineByDay(List<Expense> inWindow) {
        Map<Long, Double> m = new HashMap<>();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        for (Expense e : inWindow) {
            cal.setTime(e.getDate());
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long dayKey = cal.getTimeInMillis();
            m.put(dayKey, m.getOrDefault(dayKey, 0.0) + e.getAmount());
        }
        return m;
    }

    /**
     * Bar-style “spent” by enum category (for Spent vs Target).
     */
    private static Map<Budget.Category, Double> aggregateSpentByCategory(List<Expense> inWindow) {
        Map<Budget.Category, Double> m = new EnumMap<>(Budget.Category.class);
        for (Expense e : inWindow) {
            Budget.Category c = (e.getCategory() == null) ? Budget.Category.OTHER : e.getCategory();
            m.put(c, m.getOrDefault(c, 0.0) + e.getAmount());
        }
        return m;
    }

    /**
     * Bar-style “remaining” = budgeted – spent, for all categories.
     */
    private static Map<Budget.Category, Double> computeRemaining(
        Map<Budget.Category, Double> budgeted,
        Map<Budget.Category, Double> spent
    ) {
        Map<Budget.Category, Double> out = new EnumMap<>(Budget.Category.class);
        for (Budget.Category c : Budget.Category.values()) {
            double b = (budgeted == null) ? 0.0 : budgeted.getOrDefault(c, 0.0);
            double s = (spent == null) ? 0.0 : spent.getOrDefault(c, 0.0);
            out.put(c, b - s);
        }
        return out;
    }

    // ---------------------------------- tests ----------------------------------
    @Test
    public void pie_omitsFuture_andAggregatesByCategory() {
        Date today = utc(2025, Calendar.NOVEMBER, 9, 12, 0);
        // In window
        Expense food1 = new Expense("Lunch", 12.5, Budget.Category.FOOD, "A", today, null);
        Expense food2 = new Expense("Snack", 7.5, Budget.Category.FOOD, "B", today, null);
        Expense trans1 =
            new Expense("MARTA", 2.5, Budget.Category.TRANSPORTATION, "C", today, null);
        // Future and too-old
        Expense future = new Expense("Future", 99.0, Budget.Category.FOOD, "F",
            utc(2025, Calendar.NOVEMBER, 10, 9, 0), null);
        Expense old = new Expense("Old", 100.0, Budget.Category.FOOD, "O",
            new Date(today.getTime() - 31L * 24 * 60 * 60 * 1000), null);
        List<Expense> window =
            windowLast30Days(Arrays.asList(food1, food2, trans1, future, old), today);
        Map<String, Double> pie = aggregatePieByCategory(window);
        assertEquals(2, pie.size());
        assertEquals(20.0, pie.get("FOOD"), 1e-6);
        assertEquals(2.5, pie.get("TRANSPORTATION"), 1e-6);
        assertFalse(pie.containsKey("OTHER"));
    }

    @Test
    public void line_bucketsByMidnight_andSums_perDay() {
        Date endOfDay = utc(2025, Calendar.NOVEMBER, 9, 23, 59); // <-- instead of noon
        Expense a = new Expense("A", 10.0, Budget.Category.FOOD, "a",
            utc(2025, Calendar.NOVEMBER, 9, 8, 0), null);
        Expense b = new Expense("B", 20.0, Budget.Category.FOOD, "b",
            utc(2025, Calendar.NOVEMBER, 9, 20, 0), null);
        Expense f = new Expense("F", 99.0, Budget.Category.OTHER, "f",
            utc(2025, Calendar.NOVEMBER, 10, 9, 0), null); // future vs endOfDay
        List<Expense> window = windowLast30Days(Arrays.asList(a, b, f), endOfDay);
        Map<Long, Double> line = aggregateLineByDay(window);
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.setTime(endOfDay);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        long dayKey = c.getTimeInMillis();
        assertEquals(1, line.size());
        assertTrue(line.containsKey(dayKey));
        assertEquals(30.0, line.get(dayKey), 1e-6);
    }

    @Test
    public void spentByCategory_sums_forBarChart_and_omitsFuture() {
        Date today = utc(2025, Calendar.NOVEMBER, 9, 12, 0);
        Expense f1 = new Expense("L", 12.0, Budget.Category.FOOD, "a", today, null);
        Expense f2 = new Expense("D", 18.0, Budget.Category.FOOD, "b", today, null);
        Expense t1 = new Expense("B", 2.5, Budget.Category.TRANSPORTATION, "c", today, null);
        Expense fut = new Expense("F", 100.0, Budget.Category.FOOD, "x",
            utc(2025, Calendar.NOVEMBER, 10, 9, 0), null);
        List<Expense> window = windowLast30Days(Arrays.asList(f1, f2, t1, fut), today);
        Map<Budget.Category, Double> spent = aggregateSpentByCategory(window);
        assertEquals(30.0, spent.get(Budget.Category.FOOD), 1e-6);
        assertEquals(2.5, spent.get(Budget.Category.TRANSPORTATION), 1e-6);
        assertFalse(spent.containsKey(Budget.Category.OTHER));
    }

    @Test
    public void remaining_isBudgetMinusSpent_forAllCategories() {
        Map<Budget.Category, Double> budgeted = new EnumMap<>(Budget.Category.class);
        budgeted.put(Budget.Category.FOOD, 300.0);
        budgeted.put(Budget.Category.TRANSPORTATION, 200.0);
        budgeted.put(Budget.Category.ENTERTAINMENT, 150.0);
        budgeted.put(Budget.Category.UTILITIES, 0.0);
        budgeted.put(Budget.Category.OTHER, 0.0);
        Map<Budget.Category, Double> spent = new EnumMap<>(Budget.Category.class);
        spent.put(Budget.Category.FOOD, 30.0);
        spent.put(Budget.Category.TRANSPORTATION, 2.5);
        Map<Budget.Category, Double> remaining = computeRemaining(budgeted, spent);
        assertEquals(270.0, remaining.get(Budget.Category.FOOD), 1e-6);
        assertEquals(197.5, remaining.get(Budget.Category.TRANSPORTATION), 1e-6);
        assertEquals(150.0, remaining.get(Budget.Category.ENTERTAINMENT), 1e-6);
        assertEquals(0.0, remaining.get(Budget.Category.UTILITIES), 1e-6);
        assertEquals(0.0, remaining.get(Budget.Category.OTHER), 1e-6);
    }

    @Test
    public void olderThan30Days_isIgnored_everywhere() {
        Date today = utc(2025, Calendar.NOVEMBER, 9, 12, 0);
        Expense old = new Expense("Old", 100.0, Budget.Category.FOOD, "old",
            new Date(today.getTime() - 31L * 24 * 60 * 60 * 1000), null);
        List<Expense> window = windowLast30Days(Collections.singletonList(old), today);
        assertTrue(window.isEmpty());
        assertTrue(aggregatePieByCategory(window).isEmpty());
        assertTrue(aggregateLineByDay(window).isEmpty());
        assertTrue(aggregateSpentByCategory(window).isEmpty());
    }
}


