package com.example.sprintproject.models;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.sprintproject.objects.Budget;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class ExpenseLogModel {

    private final String userId;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private static ExpenseLogModel instance;

    private ExpenseLogModel() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in");
        }
        this.db = FirebaseFirestore.getInstance();
        this.userId = currentUser.getUid();
    }

    public static synchronized ExpenseLogModel getInstance() {
        // Re-create instance if user logs out or changes
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (instance == null) {
            instance = new ExpenseLogModel();
        } else if (currentUser == null && instance.userId != null) {
            instance = new ExpenseLogModel(); // User logged out
        } else if (currentUser != null && !currentUser.getUid().equals(instance.userId)) {
            instance = new ExpenseLogModel(); // Different user logged in
        }
        return instance;
    }

    public LiveData<List<Expense>> getExpense() {
        MutableLiveData<List<Expense>> expensesLiveData = new MutableLiveData<>();
        db.collection("users")
            .document(userId)
            .collection("expenses")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener((snapshot, e) -> {
                if (e != null || snapshot == null) {
                    expensesLiveData.setValue(null);
                    return;
                }
                List<Expense> expenses = snapshot.toObjects(Expense.class);
                expensesLiveData.setValue(expenses);
            });
        return expensesLiveData;
    }

    public LiveData<Boolean> addExpense(Expense expense) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        db.collection("users")
            .document(userId)
            .collection("expenses")
            .add(expense)
            .addOnSuccessListener(docRef -> result.setValue(true))
            .addOnFailureListener(e -> result.setValue(false));
        return result;
    }

    public LiveData<String> findBudgetRefForExpense(Expense expense) {
        MutableLiveData<String> result = new MutableLiveData<>();

        db.collection("users")
            .document(userId)
            .collection("budgets")
            .whereEqualTo("category", expense.getCategory())
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener(snapshot -> {
                if (!snapshot.isEmpty()) {
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Budget budget = doc.toObject(Budget.class);
                        if (budget != null && budget.isActive()) {
                            result.setValue(doc.getId());
                            return;
                        }
                    }

                    result.setValue(null);
                } else {
                    result.setValue(null);
                }
            })
            .addOnFailureListener(e -> result.setValue(null));

        return result;
    }


}