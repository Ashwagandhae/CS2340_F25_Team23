package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.models.BudgetsModel;

import java.util.List;

public class BudgetsViewModel extends ViewModel {
    private final BudgetsModel repository;
    private final LiveData<List<Budget>> budgets;

    public BudgetsViewModel() {
        repository = new BudgetsModel();
        budgets = repository.getBudgets();
    }

    public LiveData<List<Budget>> getBudgets() {
        return budgets;
    }

    public LiveData<Boolean> addBudget(String name, double amount, String category,
                                       String frequency, String startDate) {
        return repository.addBudget(name, amount, category, frequency, startDate);
    }
}