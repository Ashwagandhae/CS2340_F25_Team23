package com.example.sprintproject.models.objects;

import androidx.lifecycle.LiveData;

import com.example.sprintproject.models.ExpenseLogModel;

import java.util.List;

public class UserExpensesLiveData {

    public static LiveData<List<Expense>> get(String userId) {
        return ExpenseLogModel.getInstance().getExpense();
    }
}
