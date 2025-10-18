package com.example.sprintproject.viewmodels;

import androidx.lifecycle.ViewModel;
import com.example.sprintproject.models.ExpenseLogModel;

import java.util.Date;

public class ExpenseLogViewModel extends ViewModel {
    private ExpenseLogModel model = ExpenseLogModel.getInstance();
    public ExpenseLogViewModel() {
    }

    public void addExpense(Expense expense) {
        model.addExpense(expense, new ExpenseLogModel.ResultCallback() {
            @Override public void onSuccess() {
                // optional: post a LiveData event/snackbar message, etc.
            }
            @Override public void onError(Exception e) {
                // optional: expose error to the view via LiveData
            }
        });
    }

}