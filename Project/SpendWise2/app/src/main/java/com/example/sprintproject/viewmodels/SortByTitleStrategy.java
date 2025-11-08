package com.example.sprintproject.viewmodels;

import com.example.sprintproject.models.Group;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SortByTitleStrategy implements GroupSortStrategy {
    @Override
    public List<Group> sort(List<Group> groups) {
        if (groups == null) {
            return null;
        }
        List<Group> copy = new ArrayList<>(groups);
        Collections.sort(copy, new Comparator<Group>() {
            @Override
            public int compare(Group g1, Group g2) {
                String a = g1 == null || g1.getGroupName() == null ? "" : g1.getGroupName();
                String b = g2 == null || g2.getGroupName() == null ? "" : g2.getGroupName();
                return a.compareToIgnoreCase(b);
            }
        });
        return copy;
    }
}
