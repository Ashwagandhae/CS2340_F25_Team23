package com.example.sprintproject.models;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.sprintproject.objects.Budget;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.sprintproject.objects.AppDateManager;

import java.util.ArrayList;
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

    public LiveData<BudgetWithProgress> getBudgetWithProgress(String budgetId) {
        MutableLiveData<BudgetWithProgress> result = new MutableLiveData<>();

        db.collection("users").document(userId)
            .collection("budgets").document(budgetId).get()
            .addOnSuccessListener(budgetDoc -> {
                Budget budget = budgetDoc.toObject(Budget.class);
                if (budget == null) {
                    result.setValue(null);
                    return;
                }

                db.collection("users").document(userId)
                    .collection("expenses")
                    .whereEqualTo("budgetRef", budgetId)
                    .get()
                    .addOnSuccessListener(expenseSnap -> {
                        double totalSpent = 0.0;
                        for (DocumentSnapshot doc : expenseSnap.getDocuments()) {
                            Double amount = doc.getDouble("amount");
                            if (amount != null) {
                                totalSpent += amount;
                            }
                        }

                        result.setValue(new BudgetWithProgress(budgetId, budget, totalSpent));
                    })
                    .addOnFailureListener(e -> result.setValue(null));
            })
            .addOnFailureListener(e -> result.setValue(null));

        return result;
    }

    public LiveData<List<BudgetWithProgress>> getBudgetsWithProgress() {
        MutableLiveData<List<BudgetWithProgress>> result = new MutableLiveData<>();

        db.collection("users")
            .document(userId)
            .collection("budgets")
            .orderBy("startDate") // or "creationDate"
            .addSnapshotListener((snapshot, e) -> {
                if (e != null || snapshot == null) {
                    result.setValue(null);
                    return;
                }

                List<BudgetWithProgress> list = new ArrayList<>();
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    String budgetId = doc.getId();
                    Budget budget = doc.toObject(Budget.class);

                    db.collection("users")
                        .document(userId)
                        .collection("expenses")
                        .whereEqualTo("budgetRef", budgetId)
                        .get()
                        .addOnSuccessListener(expenseDocs -> {
                            double totalSpent = 0.0;
                            for (DocumentSnapshot expenseDoc : expenseDocs.getDocuments()) {
                                Double amount = expenseDoc.getDouble("amount");
                                if (amount != null) {
                                    totalSpent += amount;
                                }
                            }

                            list.add(new BudgetWithProgress(budgetId, budget, totalSpent));
                            // Update LiveData after each budget processed
                            result.setValue(new ArrayList<>(list));
                        });
                }
            });

        return result;
    }

    public void createSampleBudgetsIfEmpty() {
        db.collection("users")
            .document(userId)
            .collection("budgets")
            .get()
            .addOnSuccessListener(snapshot -> {
                if (snapshot.isEmpty()) {
                    // Use AppDateManager for the start date
                    Date today = AppDateManager.getInstance().getSelectedDate();

                    Budget groceries = new Budget(
                        "Groceries",
                        300.0,
                        Budget.Category.FOOD,
                        Budget.Frequency.MONTHLY,
                        today
                    );

                    Budget entertainment = new Budget(
                        "Entertainment",
                        150.0,
                        Budget.Category.ENTERTAINMENT,
                        Budget.Frequency.MONTHLY,
                        today
                    );

                    db.collection("users")
                        .document(userId)
                        .collection("budgets")
                        .add(groceries);

                    db.collection("users")
                        .document(userId)
                        .collection("budgets")
                        .add(entertainment);
                }
            });
    }


}