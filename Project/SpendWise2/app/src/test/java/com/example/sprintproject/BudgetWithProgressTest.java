package com.example.sprintproject;

import static org.junit.Assert.assertEquals;

import com.example.sprintproject.models.BudgetWithProgress;
import com.example.sprintproject.models.objects.Budget;

import org.junit.Test;

public class BudgetWithProgressTest {

    @Test
    public void progressAndRemaining_calculations() {
        Budget b = new Budget();
        b.setTotalAmount(100.0);

        BudgetWithProgress bp = new BudgetWithProgress("id", b, 30.0);

        assertEquals(70.0, bp.getRemaining(), 0.0001);

        assertEquals(0.3, bp.getProgressFraction(), 0.0001);

        assertEquals(70.0, bp.getSurplus(), 0.0001);
    }

    @Test
    public void progressFraction_capsAtOneAndRemainingNonNegative() {
        Budget b = new Budget();
        b.setTotalAmount(50.0);

        BudgetWithProgress bp = new BudgetWithProgress("id2", b, 100.0);

        assertEquals(0.0, bp.getRemaining(), 0.0001);

        assertEquals(1.0, bp.getProgressFraction(), 0.0001);
    }
}
