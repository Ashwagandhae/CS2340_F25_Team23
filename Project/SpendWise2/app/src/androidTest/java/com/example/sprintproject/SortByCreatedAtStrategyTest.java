package com.example.sprintproject;

import com.example.sprintproject.models.objects.AppDateManager;
import com.example.sprintproject.viewmodels.SortByCreatedAtStrategy;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class SortByCreatedAtStrategyTest {

    @Test
    public void sort_nullInput_returnsNull() {
        SortByCreatedAtStrategy strategy = new SortByCreatedAtStrategy();
        assertNull("Expected null when input is null", strategy.sort(null));
    }

    @Test
    public void sort_ordersNewestFirst_nullsLast() {
        SortByCreatedAtStrategy strategy = new SortByCreatedAtStrategy();

        AppDateManager.Group older = new AppDateManager.Group();
        older.setGroupName("older");

        AppDateManager.Group newest = new AppDateManager.Group();
        newest.setGroupName("newest");

        AppDateManager.Group nil = new AppDateManager.Group();
        nil.setGroupName("nil");

        Calendar cal = Calendar.getInstance();

        // newest: now
        Date now = cal.getTime();
        newest.setCreatedAt(now);

        // older: 2 days ago
        cal.add(Calendar.DAY_OF_MONTH, -2);
        Date twoDaysAgo = cal.getTime();
        older.setCreatedAt(twoDaysAgo);

        // nil has no createdAt => null

        List<AppDateManager.Group> list = new ArrayList<>();
        list.add(older);
        list.add(nil);
        list.add(newest);

        List<AppDateManager.Group> sorted = strategy.sort(list);

        assertNotNull(sorted);
        assertEquals("Expected first item to be newest", "newest", sorted.get(0).getGroupName());
        assertEquals("Expected second item to be older", "older", sorted.get(1).getGroupName());
        assertEquals("Expected null-createdAt last", "nil", sorted.get(2).getGroupName());
    }
}
