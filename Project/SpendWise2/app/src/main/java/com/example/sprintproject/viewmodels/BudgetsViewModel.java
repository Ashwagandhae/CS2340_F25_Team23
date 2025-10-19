package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.models.BudgetWithProgress;
import com.example.sprintproject.models.BudgetsModel;

import java.util.List;

public class BudgetsViewModel extends ViewModel {
    private final BudgetsModel repository;
    private final LiveData<List<Budget>> budgets;
    private final MutableLiveData<List<BudgetWithProgress>> budgetsWithProgress =
            new MutableLiveData<>();

    public BudgetsViewModel() {
        repository = new BudgetsModel();
        budgets = repository.getBudgets();
        repository.createSampleBudgetsIfEmpty();
        repository.observeBudgetsWithProgress(budgetsWithProgress); // now reactive
    }


    public LiveData<List<Budget>> getBudgets() {
        return budgets;
    }

    // Preferred method: pass a fully constructed Budget object
    public LiveData<Boolean> addBudget(Budget budget) {
        return repository.addBudget(budget);
    }

    public LiveData<BudgetWithProgress> getBudgetWithProgress(String budgetId) {
        return repository.getBudgetWithProgress(budgetId);
    }

    public LiveData<List<BudgetWithProgress>> getBudgetsWithProgress() {
        return budgetsWithProgress;
    }

    public LiveData<Boolean> deleteBudget(String budgetId) {
        return repository.deleteBudget(budgetId);
    }

    public void refreshBudgets() {
        repository.observeBudgetsWithProgress(budgetsWithProgress);
    }

}