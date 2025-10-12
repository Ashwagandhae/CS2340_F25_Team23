package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.ExpenseLogModel;
import com.example.sprintproject.repository.FirestoreRepository;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;

import java.util.List;

public class ExpenseLogViewModel extends ViewModel {
    private final FirestoreRepository repo =  FirestoreRepository.getInstance();
    public LiveData<List<ExpenseLogModel>> expenses() { return repo.listExpenses(); }
    public Task<DocumentReference> addExpense(ExpenseLogModel e) { return repo.addExpense(e); }
}