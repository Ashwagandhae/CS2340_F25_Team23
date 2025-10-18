package com.example.sprintproject.models;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class ExpenseLogModel {

    private final String userId;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    public ExpenseLogModel() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in");
        }
        this.db = FirebaseFirestore.getInstance();
        this.userId = currentUser.getUid();
    }
    public interface ResultCallback {
        void onSuccess();
        void onError(Exception e);
    }
    public LiveData<List<Expense>> getExpense() {
        MutableLiveData<List<Expense>> expensesLiveData = new MutableLiveData<>();
        db.collection("users")
            .document(userId)
            .collection("expense")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener((snapshot, e) -> {
            if (e != null || snapshot == null) {
                expensesLiveData.setValue(null);
                        return;
                    }
                    List<Budget> budgets = snapshot.toObjects(Budget.class);
                    expensesLiveData.setValue(expense);
              });
        return expensesLiveData;
    }

    public LiveData<Boolean> addExpense(Expense expense) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        db.collection("users")
                .document(userId)
                .collection("budgets")
                .add(expense)
                .addOnSuccessListener(docRef -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));
        return result;
    }

}