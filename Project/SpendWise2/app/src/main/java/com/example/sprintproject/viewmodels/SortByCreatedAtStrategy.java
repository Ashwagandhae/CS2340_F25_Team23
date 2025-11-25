package com.example.sprintproject.viewmodels;

import com.example.sprintproject.models.objects.AppDateManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;


public class SortByCreatedAtStrategy implements GroupSortStrategy {
    @Override
    public List<AppDateManager.Group> sort(List<AppDateManager.Group> groups) {
        if (groups == null) {
            return null;
        }
        List<AppDateManager.Group> copy = new ArrayList<>(groups);
        Collections.sort(copy, new Comparator<AppDateManager.Group>() {
            @Override
            public int compare(AppDateManager.Group g1, AppDateManager.Group g2) {
                Date d1 = g1 == null ? null : g1.getCreatedAt();
                Date d2 = g2 == null ? null : g2.getCreatedAt();
                if (d1 == null && d2 == null) {
                    return 0;
                }
                if (d1 == null) {
                    return 1; // nulls last
                }
                if (d2 == null) {
                    return -1;
                }
                // newer first
                return d2.compareTo(d1);
            }
        });
        return copy;
    }
}
