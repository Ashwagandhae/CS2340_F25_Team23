package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.Expense;
import com.example.sprintproject.models.ExpenseLogModel;

import java.util.List;

public class ExpenseLogViewModel extends ViewModel {
    private final LiveData<List<Expense>> expense;
    private final ExpenseLogModel expenseLogModel;

    public ExpenseLogViewModel() {
        expenseLogModel = ExpenseLogModel.getInstance();
        expense = expenseLogModel.getExpense();
        expenseLogModel.seedIfEmpty();
    }

    public LiveData<Boolean> addExpense(Expense expense) {
        return expenseLogModel.addExpense(expense);
    }

    public LiveData<List<Expense>> getExpense() {
        return expense;
    }

    public LiveData<String> findBudgetRefForExpense(Expense expense) {
        return expenseLogModel.findBudgetRefForExpense(expense);
    }

}