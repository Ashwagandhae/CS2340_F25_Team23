package com.example.sprintproject;

import static org.junit.Assert.assertEquals;

import com.example.sprintproject.models.BudgetWithProgress;
import com.example.sprintproject.objects.Budget;

import org.junit.Test;

public class BudgetWithProgressTest {

    @Test
    public void progressAndRemaining_calculations() {
        Budget b = new Budget();
        b.setTotalAmount(100.0);

        BudgetWithProgress bp = new BudgetWithProgress("id", b, 30.0);

        // remaining should be max(0, total - spent) = 70
        assertEquals(70.0, bp.getRemaining(), 0.0001);

        // progress fraction = min(1.0, spent/total) = 0.3
        assertEquals(0.3, bp.getProgressFraction(), 0.0001);

        // surplus = total - spent = 70
        assertEquals(70.0, bp.getSurplus(), 0.0001);
    }

    @Test
    public void progressFraction_capsAtOneAndRemainingNonNegative() {
        Budget b = new Budget();
        b.setTotalAmount(50.0);

        // spent greater than total
        BudgetWithProgress bp = new BudgetWithProgress("id2", b, 100.0);

        // remaining uses Math.max(0, total - spent)
        assertEquals(0.0, bp.getRemaining(), 0.0001);

        // progressFraction caps at 1.0
        assertEquals(1.0, bp.getProgressFraction(), 0.0001);
    }
}
