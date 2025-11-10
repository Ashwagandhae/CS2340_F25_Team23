package com.example.sprintproject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;

import com.example.sprintproject.objects.AppDateManager;
import com.example.sprintproject.viewmodels.SortByCreatedAtStrategy;

import org.junit.Test;

import java.util.Arrays;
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
