package com.example.sprintproject.viewmodels;

import androidx.lifecycle.ViewModel;
import com.example.sprintproject.objects.AppDateManager;

import java.util.Date;

public class DashboardViewModel extends ViewModel {
    private AppDateManager dateManager = AppDateManager.getInstance();

    public void setDate(Date date) {
        dateManager.setDate(date);
    }

}