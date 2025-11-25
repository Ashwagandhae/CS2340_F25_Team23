package com.example.sprintproject;

import static org.junit.Assert.assertEquals;

import com.example.sprintproject.models.objects.Budget;

import org.junit.Test;

import java.util.Locale;

public class ExpenseAdapterPrettyCategoryTest {

    private static String prettyCategory(Budget.Category cat) {
        if (cat == null) {
            return "OTHER";
        }
        // FOOD -> Food, TRANSPORTATION -> Transportation
        String s = cat.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    @Test
    public void prettyCategory_basicEnums() {
        assertEquals("Food", prettyCategory(Budget.Category.FOOD));
        assertEquals("Transportation", prettyCategory(Budget.Category.TRANSPORTATION));
        assertEquals("Entertainment", prettyCategory(Budget.Category.ENTERTAINMENT));
        assertEquals("Utilities", prettyCategory(Budget.Category.UTILITIES));
        assertEquals("Other", prettyCategory(Budget.Category.OTHER));
    }

    @Test
    public void prettyCategory_nullReturnsOther() {
        assertEquals("OTHER", prettyCategory(null));
    }
}
