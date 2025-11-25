package com.example.sprintproject.models.objects;

import androidx.lifecycle.LiveData;

import com.example.sprintproject.models.BudgetsModel;

import java.util.List;

public class UserBudgetsLiveData {

    private static BudgetsModel budgetsModel = null;

    public static LiveData<List<Budget>> get(String userId) {
        if (budgetsModel == null) {
            budgetsModel = new BudgetsModel();
        }
        return budgetsModel.getBudgets();
    }
}
