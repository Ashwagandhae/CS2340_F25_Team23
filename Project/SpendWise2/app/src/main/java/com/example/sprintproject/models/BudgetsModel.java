package com.example.sprintproject.models;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.sprintproject.objects.Budget;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.sprintproject.objects.AppDateManager;

import java.util.Date;
import java.util.List;

public class BudgetsModel {
    private final FirebaseFirestore db;
    private final String userId;
    private final Date date;

    public BudgetsModel() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in");
        }
        this.db = FirebaseFirestore.getInstance();
        this.userId = currentUser.getUid();
        this.date = AppDateManager.getInstance().getSelectedDate();
    }

    public LiveData<List<Budget>> getBudgets() {
        MutableLiveData<List<Budget>> budgetsLiveData = new MutableLiveData<>();

        db.collection("users")
                .document(userId)
                .collection("budgets")
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) {
                        budgetsLiveData.setValue(null);
                        return;
                    }
                    List<Budget> budgets = snapshot.toObjects(Budget.class);
                    budgetsLiveData.setValue(budgets);
                });

        return budgetsLiveData;
    }

    public LiveData<Boolean> addBudget(Budget budget) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        // Add createdAt timestamp for sorting and tracking
        db.collection("users")
                .document(userId)
                .collection("budgets")
                .add(budget)
                .addOnSuccessListener(docRef -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));

        return result;
    }
}