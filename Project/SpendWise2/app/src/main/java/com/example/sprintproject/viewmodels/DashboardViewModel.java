package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.BudgetWithProgress;
import com.example.sprintproject.models.BudgetsModel;
import com.example.sprintproject.models.DashboardModel;
import com.example.sprintproject.models.ExpenseLogModel;
import com.example.sprintproject.objects.AppDateManager;
import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.objects.Expense;

import com.example.sprintproject.viewmodels.ReminderViewModel;
import com.example.sprintproject.viewmodels.ReminderStrategy;
import com.example.sprintproject.viewmodels.ExpenseReminderStrategy;


import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardViewModel extends ViewModel {
    private final DashboardModel repository;
    private final BudgetsModel budgetsModel;
    private final MutableLiveData<Boolean> logoutEvent = new MutableLiveData<>();
    private final MutableLiveData<List<BudgetWithProgress>> liveBudgetProgress =
        new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private MutableLiveData<Map<Budget.Category, Double>> spentByCategory =
        new MutableLiveData<>(new HashMap<>());
    private MutableLiveData<Map<Budget.Category, Double>> remainingByCategory =
        new MutableLiveData<>(new HashMap<>());
    private MutableLiveData<Double> totalBudget = new MutableLiveData<>(0.0);
    private AppDateManager dateManager = AppDateManager.getInstance();
    private List<BudgetWithProgress> budgetsWithProgress = new ArrayList<>();
    private final Observer<List<BudgetWithProgress>> budgetObserver =
        this::onBudgetProgressUpdated;
    private ExpenseLogModel expenseLogModel;
    private MutableLiveData<Map<String, Double>> pieData = new MutableLiveData<>(new HashMap<>());
    private MutableLiveData<Map<Long, Double>> spendingByDay =
        new MutableLiveData<>(new HashMap<>());

    private final MutableLiveData<ReminderViewModel> missedExpenseReminder =
            new MutableLiveData<>(null);

    private final ReminderStrategy missedExpenseStrategy =
            new ExpenseReminderStrategy();

    private boolean hasEmittedMissedExpenseReminder = false;




    public DashboardViewModel() {
        repository = new DashboardModel();
        budgetsModel = new BudgetsModel();
        budgetsModel.observeBudgetsWithProgress(liveBudgetProgress);
        liveBudgetProgress.observeForever(budgetObserver);
        expenseLogModel = ExpenseLogModel.getInstance();
        expenseLogModel.seedIfEmpty();
        expenseLogModel.getExpense().observeForever(this::processExpensesForCharts);
    }

    private void onBudgetProgressUpdated(List<BudgetWithProgress> incoming) {
        if (incoming == null) {
            budgetsWithProgress = new ArrayList<>();
            aggregateByCategory();
            return;
        }

        List<BudgetWithProgress> activeBudgets = new ArrayList<>();
        for (BudgetWithProgress bwp : incoming) {
            if (bwp != null
                && bwp.getBudget() != null
                && bwp.getBudget().isActive()) {
                activeBudgets.add(bwp);
            }
        }

        budgetsWithProgress = activeBudgets;
        aggregateByCategory();
    }

    public void setDate(Date date) {
        dateManager.setDate(date);
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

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
                if (data == null) {
                    budgetsWithProgress = new ArrayList<>();
                } else {
                    List<BudgetWithProgress> activeBudgets = new ArrayList<>();
                    for (BudgetWithProgress bwp : data) {
                        if (bwp != null
                            && bwp.getBudget() != null
                            && bwp.getBudget().isActive()) {
                            activeBudgets.add(bwp);
                        }
                    }
                    budgetsWithProgress = activeBudgets;
                }
                aggregateByCategory();
            })
            .addOnFailureListener(e -> errorMessage.setValue(e.getMessage()));
    }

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

    @Override
    protected void onCleared() {
        super.onCleared();
        liveBudgetProgress.removeObserver(budgetObserver);
    }

    private void processExpensesForCharts(List<Expense> expenses) {
        if (expenses == null) {
            pieData.setValue(new HashMap<>());
            spendingByDay.setValue(new HashMap<>());
            return;
        }

        Date selected = dateManager.getSelectedDate();
        long endMillis = selected.getTime();
        long startMillis = endMillis - (30L * 24 * 60 * 60 * 1000);

        Map<String, Double> categorySums = new HashMap<>();
        Map<Long, Double> daySums = new HashMap<>();

        java.util.Calendar cal = java.util.Calendar.getInstance();

        for (Expense e : expenses) {
            if (e == null || e.getDate() == null || e.getAmount() == null) {
                continue;
            }
            long t = e.getDate().getTime();
            if (t < startMillis || t > endMillis) {
                continue;
            }

            String cat = e.getCategory() == null ? "Other" : e.getCategory().name();
            categorySums.put(cat, categorySums.getOrDefault(cat, 0.0) + e.getAmount());

            cal.setTimeInMillis(t);
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
            cal.set(java.util.Calendar.MINUTE, 0);
            cal.set(java.util.Calendar.SECOND, 0);
            cal.set(java.util.Calendar.MILLISECOND, 0);
            long dayKey = cal.getTimeInMillis();
            daySums.put(dayKey, daySums.getOrDefault(dayKey, 0.0) + e.getAmount());
        }

        pieData.setValue(categorySums);
        spendingByDay.setValue(daySums);

        evaluateMissedExpenseReminder(expenses);
    }

    public LiveData<Map<String, Double>> getPieData() {
        return pieData;
    }

    public LiveData<Map<Long, Double>> getSpendingByDay() {
        return spendingByDay;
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

    public LiveData<ReminderViewModel> getMissedExpenseReminder() {
        return missedExpenseReminder;
    }

    private void evaluateMissedExpenseReminder(List<Expense> expenses) {
        if (hasEmittedMissedExpenseReminder) {
            return; // avoid showing it multiple times in the same session
        }

        if (expenses == null || expenses.isEmpty()) {
            return;
        }

        // getExpense() orders by date DESC, so the first valid expense is the most recent.
        Date lastExpenseDate = null;
        for (Expense e : expenses) {
            if (e != null && e.getDate() != null) {
                lastExpenseDate = e.getDate();
                break;
            }
        }

        if (lastExpenseDate == null) {
            return;
        }

        Date today = new Date();

        ReminderViewModel reminder = missedExpenseStrategy.buildReminderIfNeeded(
                lastExpenseDate,
                today
        );

        if (reminder != null) {
            hasEmittedMissedExpenseReminder = true;
            missedExpenseReminder.setValue(reminder);
        }
    }


}