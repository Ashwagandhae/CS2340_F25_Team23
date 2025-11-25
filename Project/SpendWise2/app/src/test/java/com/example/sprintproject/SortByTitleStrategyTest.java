package com.example.sprintproject;

import com.example.sprintproject.models.objects.AppDateManager;
import com.example.sprintproject.viewmodels.SortByTitleStrategy;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SortByTitleStrategyTest {

    @Test
    public void sort_nullInput_returnsNull() {
        SortByTitleStrategy strategy = new SortByTitleStrategy();
        assertNull("Expected null when input is null", strategy.sort(null));
    }

    @Test
    public void sort_isCaseInsensitive_alphabeticalOrder() {
        SortByTitleStrategy strategy = new SortByTitleStrategy();

        AppDateManager.Group g1 = new AppDateManager.Group();
        g1.setGroupName("banana");

        AppDateManager.Group g2 = new AppDateManager.Group();
        g2.setGroupName("Apple");

        AppDateManager.Group g3 = new AppDateManager.Group();
        g3.setGroupName("carrot");

        List<AppDateManager.Group> list = new ArrayList<>();
        list.add(g1);
        list.add(g2);
        list.add(g3);

        List<AppDateManager.Group> sorted = strategy.sort(list);

        assertNotNull(sorted);
        assertEquals("Apple", sorted.get(0).getGroupName());
        assertEquals("banana", sorted.get(1).getGroupName());
        assertEquals("carrot", sorted.get(2).getGroupName());
    }
}
