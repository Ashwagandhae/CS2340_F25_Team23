package com.example.sprintproject.models;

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

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (instance == null) {
            instance = new ExpenseLogModel();
        } else if (currentUser == null && instance.userId != null) {
            instance = new ExpenseLogModel();
        } else if (currentUser != null && !currentUser.getUid().equals(instance.userId)) {
            instance = new ExpenseLogModel();
        }
        return instance;
    }

    private CollectionReference expensesRef() {
        return db.collection("users").document(userId).collection("expenses");
    }

    private CollectionReference budgetsRef() {
        return db.collection("users").document(userId).collection("budgets");
    }

    public LiveData<List<Expense>> getExpense() {
        MutableLiveData<List<Expense>> live = new MutableLiveData<>();
        expensesRef().orderBy("date", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, err) -> {
                    if (err != null || snap == null) {
                        live.setValue(Collections.emptyList());
                        return;
                    }
                    List<Expense> items = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        Expense e = d.toObject(Expense.class);
                        if (e != null) {
                            e.setId(d.getId());
                            items.add(e);
                        }
                    }
                    live.setValue(items);
                });
        return live;
    }

    public LiveData<Boolean> addExpense(Expense expense) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        // Add the expense document first
        expensesRef().add(expense)
                .addOnSuccessListener(docRef -> {
                    String budgetRef = expense.getBudgetRef();
                    if (budgetRef == null || budgetRef.isEmpty()) {
                        result.setValue(true);
                        return;
                    }
                    updateBudgetTotals(budgetRef, expense.getAmount(), result);
                })
                .addOnFailureListener(err -> result.setValue(false));

        return result;
    }


    public void seedIfEmpty() {
        expensesRef()
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        Date today = AppDateManager.getInstance().getSelectedDate();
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
                        expensesRef().add(lunch);
                        expensesRef().add(marta);
                    }
                });
    }

    private void updateBudgetTotals(String budgetRef, Double expenseAmount,
                                    MutableLiveData<Boolean> result) {
        if (expenseAmount == null) {
            result.setValue(true);
            return;
        }

        DocumentReference budgetDoc = budgetsRef().document(budgetRef);
        db.runTransaction((Transaction.Function<Void>) transaction -> {
                    DocumentSnapshot snapshot = transaction.get(budgetDoc);
                    double currentSpent = 0.0;
                    Double spentValue = snapshot.getDouble("spent");
                    if (spentValue != null) {
                        currentSpent = spentValue;
                    }

                    double newSpentTotal = currentSpent + expenseAmount;

                    Map<String, Object> updates = new HashMap<>();
                    updates.put("spent", newSpentTotal);
                    updates.put("calculatedSpentToDate", newSpentTotal);

                    Double totalAmount = snapshot.getDouble("totalAmount");
                    if (totalAmount != null) {
                        double newRemaining = Math.max(totalAmount - newSpentTotal, 0.0);
                        updates.put("remaining", newRemaining);
                    }

                    transaction.update(budgetDoc, updates);
                    return null;
                }).addOnSuccessListener(unused -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));
    }

    public LiveData<Boolean> deleteExpense(Expense expense) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        if (expense == null || expense.getId() == null) {
            result.setValue(false);
            return result;
        }

        expensesRef().document(expense.getId())
                .delete()
                .addOnSuccessListener(unused -> {
                    String budgetRef = expense.getBudgetRef();
                    if (budgetRef == null || budgetRef.isEmpty()) {
                        result.setValue(true);
                    } else {
                        updateBudgetTotals(budgetRef, -expense.getAmount(), result);
                    }
                })
                .addOnFailureListener(e -> result.setValue(false));

        return result;
    }

}
