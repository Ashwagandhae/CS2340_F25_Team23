package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.BudgetWithProgress;
import com.example.sprintproject.models.DashboardModel;
import com.example.sprintproject.objects.AppDateManager;
import com.example.sprintproject.objects.Budget;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardViewModel extends ViewModel {
    private final DashboardModel repository;
    private MutableLiveData<Map<Budget.Category, Double>> spentByCategory =
        new MutableLiveData<>(new HashMap<>());
    private MutableLiveData<Map<Budget.Category, Double>> remainingByCategory =
        new MutableLiveData<>(new HashMap<>());
    private MutableLiveData<Double> totalBudget = new MutableLiveData<>(0.0);
    private AppDateManager dateManager = AppDateManager.getInstance();
    private final MutableLiveData<Boolean> logoutEvent = new MutableLiveData<>();
    private List<BudgetWithProgress> budgetsWithProgress = new ArrayList<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);

    public DashboardViewModel() {
        repository = new DashboardModel();

    }

    public void setDate(Date date) {
        dateManager.setDate(date);
    }

    public LiveData<String> getErrorMessage() { return errorMessage; }

    public LiveData<Boolean> getLogoutEvent() {
        return logoutEvent;
    }

    public void logout() {
        repository.signOut();
        logoutEvent.setValue(true);
    }

    public void loadDashboardData() {
        repository.loadDashboardData()
            .addOnSuccessListener(data -> {
                budgetsWithProgress = data;
                aggregateByCategory();
            })
                .addOnFailureListener(e -> errorMessage.setValue(e.getMessage()));
    }

//        db.collection("users").document(userId).collection("budgets").get()
//            .addOnSuccessListener(snapshot -> {
//                budgetsWithProgress = new ArrayList<>();
//                for (DocumentSnapshot doc : snapshot.getDocuments()) {
//                    Budget budget = doc.toObject(Budget.class);
//                    if (budget != null && budget.isActive()) {
//                        String budgetId = doc.getId();
//                        // Get the actual spent amount from the document
//                        double spent =
//                            doc.getDouble("spent") != null ? doc.getDouble("spent") : 0.0;
//                        BudgetWithProgress bwp = new BudgetWithProgress(budgetId, budget, spent);
//                        budgetsWithProgress.add(bwp);
//                    }
    //  }
    private void aggregateByCategory() {
        Map<Budget.Category, Double> spentMap = new HashMap<>();
        Map<Budget.Category, Double> budgetedMap = new HashMap<>();
        Map<Budget.Category, Double> remainingMap = new HashMap<>();
        double totalBudgetAmount = 0.0;

        for (BudgetWithProgress bwp : budgetsWithProgress) {
            Budget.Category category = bwp.getBudget().getCategory();
            double totalAmount = bwp.getBudget().getTotalAmount();
            // Fix: Make sure getTotalSpent returns the submitted amount (58)
            double spent = bwp.getTotalSpent();

            // Update spent amounts with the actual spent amount
            spentMap.put(category,
                spentMap.getOrDefault(category, 0.0) + spent);

            // Update budgeted amounts
            budgetedMap.put(category,
                budgetedMap.getOrDefault(category, 0.0) + totalAmount);

            // Calculate remaining as (total - spent)
            double remaining = totalAmount - spent;
            remainingMap.put(category,
                remainingMap.getOrDefault(category, 0.0) + remaining);

            // Update total budget
            totalBudgetAmount += totalAmount;
        }

        // Update LiveData objects with correct values
        spentByCategory.setValue(spentMap);
        remainingByCategory.setValue(remainingMap);
        totalBudget.setValue(totalBudgetAmount);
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