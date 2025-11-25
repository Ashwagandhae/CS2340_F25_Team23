package com.example.sprintproject.viewmodels;

import com.example.sprintproject.models.objects.AppDateManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SortByTitleStrategy implements GroupSortStrategy {
    @Override
    public List<AppDateManager.Group> sort(List<AppDateManager.Group> groups) {
        if (groups == null) {
            return null;
        }
        List<AppDateManager.Group> copy = new ArrayList<>(groups);
        Collections.sort(copy, new Comparator<AppDateManager.Group>() {
            @Override
            public int compare(AppDateManager.Group g1, AppDateManager.Group g2) {
                String a = g1 == null || g1.getGroupName() == null ? "" : g1.getGroupName();
                String b = g2 == null || g2.getGroupName() == null ? "" : g2.getGroupName();
                return a.compareToIgnoreCase(b);
            }
        });
        return copy;
    }
}
