package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.BudgetWithProgress;
import com.example.sprintproject.objects.AppDateManager;
import com.google.firebase.auth.FirebaseAuth;
import com.example.sprintproject.objects.Budget;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import java.util.Date;

public class DashboardViewModel extends ViewModel {
    private MutableLiveData<Map<Budget.Category, Double>> spentByCategory = new MutableLiveData<>(new HashMap<>());
    private MutableLiveData<Map<Budget.Category, Double>> remainingByCategory = new MutableLiveData<>(new HashMap<>());
    private MutableLiveData<Double> totalBudget = new MutableLiveData<>(0.0);
    private FirebaseFirestore db;
    private AppDateManager dateManager = AppDateManager.getInstance();
    private final MutableLiveData<Boolean> logoutEvent = new MutableLiveData<>();

    public DashboardViewModel() {
        db = FirebaseFirestore.getInstance();
    }

    public void setDate(Date date) {
        dateManager.setDate(date);
    }

    public LiveData<Boolean> getLogoutEvent() {
        return logoutEvent;
    }

    public void logout() {
        FirebaseAuth.getInstance().signOut();
        logoutEvent.setValue(true);
    }

    public void loadDashboardData() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("users").document(userId).collection("budgets").get()
                .addOnSuccessListener(snapshot -> {
                    List<Budget> budgets = snapshot.toObjects(Budget.class);
                    List<Budget> activeBudgets = new ArrayList<>();
                    for (Budget budget : budgets) {
                        if (budget.isActive()) {
                            activeBudgets.add(budget);
                        }
                    }
                    aggregateByCategory(budgets);
                } );


//        db.child("budgets").child(userId).get().addOnSuccessListener(snapshot -> {
//            Map<Budget.Category, Double> spent = new HashMap<>();
//            Map<Budget.Category, Double> remaining = new HashMap<>();
//            double total = 0.0;
//
//            // Initialize maps
//            for (Budget.Category category : Budget.Category.values()) {
//                spent.put(category, 0.0);
//                remaining.put(category, 0.0);
//            }
//
//
//            // Calculate totals
//            for (DataSnapshot budgetSnapshot : snapshot.getChildren()) {
//                BudgetWithProgress budget = new BudgetWithProgress(budgetSnapshot.)
//                if (budget != null && budget.isActive()) {
//                    Budget.Category category = budget.getCategory();
//                    spent.put(category, spent.get(category) + budget.getCalculatedSpentToDate());
//                    remaining.put(category, remaining.get(category) + budget.getRemaining());
//                    total += budget.getTotalAmount();
//                }
//            }

    }

    private void aggregateByCategory(List<Budget> budgets) {
        Map<String, Double> spentByCategory = new HashMap<>();
        Map<String, Double> totalByCategory = new HashMap<>();

        for (Budget budget: budgets) {
            String category = budget.getCategory().toString();
            Double totalAmount = budget.getTotalAmount();
            totalByCategory.put(category, totalByCategory.getOrDefault(category, 0.0) + totalAmount);
            Double spent = budget.getCalculatedSpentToDate(
        }
    }

    public LiveData<Map<Budget.Category, Double>> getSpentByCategory() {
        return spentByCategory;
    }

    public LiveData<Map<Budget.Category, Double>> getRemainingByCategory() {
        return remainingByCategory;
    }

    public LiveData<Double> getTotalBudget() {
        return totalBudget;
    }
}