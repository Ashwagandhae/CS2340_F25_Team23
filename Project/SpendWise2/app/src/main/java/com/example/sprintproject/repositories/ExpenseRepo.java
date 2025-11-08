package com.example.sprintproject.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.sprintproject.objects.AppDateManager;
import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.objects.Expense;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.Transaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Handles Firestore operations for expenses.
 * Automatically associates expenses with the latest active budget in the same category.
 */
public class ExpenseRepo {
    private static ExpenseRepo instance;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    private final String userId;

    private ExpenseRepo() {
        this.auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) throw new IllegalStateException("No user logged in");
        this.userId = user.getUid();
        this.db = FirebaseFirestore.getInstance();
    }

    public static synchronized ExpenseRepo getInstance() {
        if (instance == null) {
            instance = new ExpenseRepo();
        } else {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null || !user.getUid().equals(instance.userId)) {
                instance = new ExpenseRepo();
            }
        }
        return instance;
    }

    private CollectionReference expensesRef() {
        return db.collection("users")
                .document(userId)
                .collection("expense");
    }

    private CollectionReference budgetsRef() {
        return db.collection("users")
                .document(userId)
                .collection("budget");
    }

    // region CRUD

    public LiveData<List<Expense>> getAllExpenses() {
        MutableLiveData<List<Expense>> data = new MutableLiveData<>();
        expensesRef().orderBy("date", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, err) -> {
                    if (err != null || snap == null) {
                        data.setValue(Collections.emptyList());
                        return;
                    }
                    List<Expense> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        Expense e = doc.toObject(Expense.class);
                        if (e != null) e.setId(doc.getId());
                        list.add(e);
                    }
                    data.setValue(list);
                });
        return data;
    }

    /**
     * Adds an expense and updates the most recent active budget for that category.
     */
    public LiveData<Boolean> addExpense(Expense expense) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        budgetsRef()
                .whereEqualTo("category", expense.getCategory())
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(snapshot -> {
                    DocumentSnapshot latestBudgetDoc =
                            snapshot.isEmpty() ? null : snapshot.getDocuments().get(0);

                    db.runTransaction((Transaction.Function<Void>) transaction -> {
                                DocumentReference newExpenseRef = expensesRef().document();

                                if (latestBudgetDoc != null && latestBudgetDoc.exists()) {
                                    DocumentReference budgetRef = latestBudgetDoc.getReference();
                                    Budget latestBudget = transaction.get(budgetRef).toObject(Budget.class);

                                    if (latestBudget != null && latestBudget.isActive()) {
                                        double currentSpent = latestBudget.getCalculatedSpentToDate();
                                        double expenseAmount = expense.getAmount() != null ? expense.getAmount() : 0.0;
                                        double newSpent = currentSpent + expenseAmount;
                                        double newRemaining = latestBudget.getTotalAmount() - newSpent;

                                        transaction.update(budgetRef, "calculatedSpentToDate", newSpent);
                                        transaction.update(budgetRef, "remaining", newRemaining);

                                        expense.setBudgetRef(budgetRef.getId());
                                    }
                                }

                                transaction.set(newExpenseRef, expense);
                                return null;
                            }).addOnSuccessListener(v -> result.setValue(true))
                            .addOnFailureListener(e -> result.setValue(false));
                })
                .addOnFailureListener(e -> result.setValue(false));

        return result;
    }

    public LiveData<Boolean> deleteExpense(String id) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        expensesRef().document(id)
                .delete()
                .addOnSuccessListener(v -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));
        return result;
    }

    // endregion

    // region Seed Data

    public void seedIfEmpty() {
        expensesRef().get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        Date today = AppDateManager.getInstance().getSelectedDate();

                        Expense lunch = new Expense(
                                "Lunch",
                                12.5,
                                Budget.Category.FOOD,
                                "Food @ Tech Square",
                                today,
                                null
                        );
                        Expense marta = new Expense(
                                "MARTA",
                                2.5,
                                Budget.Category.TRANSPORTATION,
                                "Midtown → Campus",
                                today,
                                null
                        );
                        addExpense(lunch);
                        addExpense(marta);
                    }
                });
    }

    // endregion
}
