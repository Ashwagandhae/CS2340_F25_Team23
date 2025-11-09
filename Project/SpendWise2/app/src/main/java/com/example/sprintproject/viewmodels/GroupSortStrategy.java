package com.example.sprintproject.viewmodels;

import com.example.sprintproject.objects.AppDateManager;

import java.util.List;


public interface GroupSortStrategy {
    List<AppDateManager.Group> sort(List<AppDateManager.Group> groups);
}
