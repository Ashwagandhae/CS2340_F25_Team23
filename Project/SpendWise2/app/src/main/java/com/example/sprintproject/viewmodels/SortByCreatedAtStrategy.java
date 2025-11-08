package com.example.sprintproject.viewmodels;

import com.example.sprintproject.models.Group;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;


public class SortByCreatedAtStrategy implements GroupSortStrategy {
    @Override
    public List<Group> sort(List<Group> groups) {
        if (groups == null) {
            return null;
        }
        List<Group> copy = new ArrayList<>(groups);
        Collections.sort(copy, new Comparator<Group>() {
            @Override
            public int compare(Group g1, Group g2) {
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
