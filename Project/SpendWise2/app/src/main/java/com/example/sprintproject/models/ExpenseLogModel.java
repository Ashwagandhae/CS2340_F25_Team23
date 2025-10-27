package com.example.sprintproject.models;

import com.example.sprintproject.objects.AppDateManager;
import com.example.sprintproject.objects.Budget;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.example.sprintproject.objects.FirebaseProvider;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class ExpenseLogModel {
    private final String userId;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    private final FirebaseProvider firebaseProvider;
    private static ExpenseLogModel instance;

    private ExpenseLogModel() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in");
        }
        // Use centralized provider so dependencies can be injected later
        this.firebaseProvider = new FirebaseProvider();
        this.db = firebaseProvider.getFirestore();
        this.auth = firebaseProvider.getAuth();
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

    private CollectionReference expensesRef() {
        return db.collection("users").document(userId).collection("expenses");
    }

    // ---- Expenses ----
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
        expensesRef().add(expense)
                .addOnSuccessListener(docRef -> result.setValue(true))
                .addOnFailureListener(err -> result.setValue(false));
        return result;
    }

    // Seed demo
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
                        expensesRef().add(lunch);
                        expensesRef().add(marta);
                    }
                });
    }
}

