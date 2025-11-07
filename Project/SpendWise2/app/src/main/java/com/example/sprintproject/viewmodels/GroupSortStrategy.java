package com.example.sprintproject.viewmodels;

import com.example.sprintproject.models.Group;

import java.util.List;


public interface GroupSortStrategy {
    List<Group> sort(List<Group> groups);
}
