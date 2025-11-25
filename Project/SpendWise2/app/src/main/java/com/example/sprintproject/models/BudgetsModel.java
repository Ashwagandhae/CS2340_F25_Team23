package com.example.sprintproject.models;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.sprintproject.objects.AppDateManager;
import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.objects.Expense;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.SetOptions;
import java.util.Collections;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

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
                    List<Budget> budgets = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Budget b = doc.toObject(Budget.class);
                        if (b != null) {
                            b.setFirestoreId(doc.getId());
                            budgets.add(b);
                        }
                    }
                    budgetsLiveData.setValue(budgets);

                });

        return budgetsLiveData;
    }

    public LiveData<Boolean> addBudget(Budget budget) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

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

    public void observeBudgetsWithProgress(MutableLiveData<List<BudgetWithProgress>> result) {
        db.collection("users")
                .document(userId)
                .collection("budgets")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((budgetSnapshot, e) -> {
                    if (e != null || budgetSnapshot == null) {
                        result.setValue(null);
                        return;
                    }

                    List<DocumentSnapshot> budgetDocs = budgetSnapshot.getDocuments();

                    db.collection("users")
                            .document(userId)
                            .collection("expenses")
                            .addSnapshotListener((expenseSnapshot, ex) -> {
                                if (ex != null || expenseSnapshot == null) {
                                    result.setValue(null);
                                    return;
                                }

                                List<DocumentSnapshot> expenseDocs = expenseSnapshot.getDocuments();
                                List<BudgetWithProgress> finalList = new ArrayList<>();

                                for (DocumentSnapshot budgetDoc : budgetDocs) {
                                    String budgetId = budgetDoc.getId();
                                    Budget budget = budgetDoc.toObject(Budget.class);

                                    double totalSpent = 0.0;
                                    for (DocumentSnapshot expenseDoc : expenseDocs) {
                                        String ref = expenseDoc.getString("budgetRef");
                                        if (budgetId.equals(ref)) {
                                            Double amount = expenseDoc.getDouble("amount");
                                            if (amount != null) {
                                                totalSpent += amount;
                                            }
                                        }
                                    }

                                    finalList.add(new BudgetWithProgress(budgetId, budget, totalSpent));
                                }

                                result.setValue(finalList);
                            });
                });
    }

    public void createSampleBudgetsIfEmpty() {
        // Use a transaction on the user document to ensure seeding only happens once
        final DocumentReference userDoc = db.collection("users").document(userId);
        db.runTransaction((com.google.firebase.firestore.Transaction.Function<Void>) transaction -> {
            DocumentSnapshot userSnap = transaction.get(userDoc);
            Boolean seeded = userSnap.getBoolean("initialSeedDone");
            if (seeded != null && seeded) {
                return null; // already seeded by another caller
            }

            Date today = AppDateManager.getInstance().getSelectedDate();

            Budget groceries = new Budget(
                    "Groceries",
                    300.0,
                    Budget.Category.FOOD.toString(),
                    Budget.Frequency.MONTHLY.toString(),
                    today);

            Budget entertainment = new Budget(
                    "Entertainment",
                    150.0,
                    Budget.Category.ENTERTAINMENT.toString(),
                    Budget.Frequency.WEEKLY.toString(),
                    today);

            // prepare new docs for budgets
            DocumentReference gRef = userDoc.collection("budgets").document();
            DocumentReference eRef = userDoc.collection("budgets").document();

            transaction.set(gRef, groceries);
            transaction.set(eRef, entertainment);

            // Also create sample expenses so seeding is complete regardless of caller order
            Expense lunch = new Expense(
                    "Lunch",
                    12.5,
                    Budget.Category.FOOD,
                    "Food @ Tech Square",
                    today,
                    null);

            Expense marta = new Expense(
                    "MARTA",
                    2.5,
                    Budget.Category.TRANSPORTATION,
                    "Midtown → Campus",
                    today,
                    null);

            DocumentReference lRef = userDoc.collection("expenses").document();
            DocumentReference mRef = userDoc.collection("expenses").document();

            transaction.set(lRef, lunch);
            transaction.set(mRef, marta);

            // mark seeded so other callers skip (use set with merge so it works
            // even if the user doc does not yet exist)
            transaction.set(userDoc, Collections.singletonMap("initialSeedDone", true), SetOptions.merge());

            return null;
        }).addOnFailureListener(e -> {
            // ignore - seeding is optional
        });
    }

    public LiveData<Boolean> deleteBudget(String budgetId) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        db.collection("users")
                .document(userId)
                .collection("budgets")
                .document(budgetId)
                .delete()
                .addOnSuccessListener(aVoid -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));

        return result;
    }

}