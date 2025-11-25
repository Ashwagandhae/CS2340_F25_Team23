package com.example.sprintproject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import com.example.sprintproject.models.objects.AppDateManager;
import com.example.sprintproject.viewmodels.SortByCreatedAtStrategy;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class SavingsCirclesStrategyTest {

    @Test
    public void sortByCreatedAtPlacesNewestGroupsFirst() {
        SortByCreatedAtStrategy strategy = new SortByCreatedAtStrategy();

        AppDateManager.Group newest = buildGroup("Groceries Circle", daysFromEpoch(30));
        AppDateManager.Group older = buildGroup("Travel Circle", daysFromEpoch(5));
        AppDateManager.Group noDate = buildGroup("No Date", null);

        List<AppDateManager.Group> input = Arrays.asList(noDate, older, newest);
        List<AppDateManager.Group> sorted = strategy.sort(input);

        assertNotSame("Strategy should not mutate original list", input, sorted);
        assertEquals(Arrays.asList(newest, older, noDate), sorted);
    }

    @Test
    public void sortByCreatedAtWithEmptyListReturnsEmptyList() {
        SortByCreatedAtStrategy strategy = new SortByCreatedAtStrategy();

        List<AppDateManager.Group> input = Collections.emptyList();
        List<AppDateManager.Group> sorted = strategy.sort(input);

        assertNotSame(input, sorted);
        assertTrue("Sorted list should be empty", sorted.isEmpty());
    }

    @Test
    public void sortByCreatedAtOrdersMultipleDatedGroupsDescending() {
        SortByCreatedAtStrategy strategy = new SortByCreatedAtStrategy();

        AppDateManager.Group g1 = buildGroup("Week 1", daysFromEpoch(1));
        AppDateManager.Group g2 = buildGroup("Week 2", daysFromEpoch(10));
        AppDateManager.Group g3 = buildGroup("Week 3", daysFromEpoch(20));

        List<AppDateManager.Group> input = Arrays.asList(g2, g1, g3);
        List<AppDateManager.Group> sorted = strategy.sort(input);

        assertEquals(Arrays.asList(g3, g2, g1), sorted);
    }

    @Test
    public void sortByCreatedAtKeepsNullDatesAtTheEnd() {
        SortByCreatedAtStrategy strategy = new SortByCreatedAtStrategy();

        AppDateManager.Group dated1 = buildGroup("Dated 1", daysFromEpoch(15));
        AppDateManager.Group dated2 = buildGroup("Dated 2", daysFromEpoch(5));
        AppDateManager.Group null1 = buildGroup("Null 1", null);
        AppDateManager.Group null2 = buildGroup("Null 2", null);

        List<AppDateManager.Group> input = Arrays.asList(null1, dated2, null2, dated1);
        List<AppDateManager.Group> sorted = strategy.sort(input);

        assertTrue(sorted.get(0) == dated1 || sorted.get(0) == dated2);
        assertTrue(sorted.get(1) == dated1 || sorted.get(1) == dated2);

        List<AppDateManager.Group> tail = sorted.subList(2, 4);
        assertTrue(tail.contains(null1));
        assertTrue(tail.contains(null2));
    }

    // Helper

    private AppDateManager.Group buildGroup(String name, Date createdAt) {
        AppDateManager.Group group = new AppDateManager.Group();
        group.setGroupName(name);
        group.setCreatedAt(createdAt);
        return group;
    }

    private Date daysFromEpoch(int days) {
        return new Date(days * 24L * 60L * 60L * 1000L);
    }
}
