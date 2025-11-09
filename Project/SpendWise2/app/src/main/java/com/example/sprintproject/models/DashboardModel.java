package com.example.sprintproject.models;

import com.example.sprintproject.objects.Budget;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class DashboardModel {
    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    public DashboardModel() {
        this.auth = FirebaseAuth.getInstance();
        this.db = FirebaseFirestore.getInstance();
    }

    public String getCurrentUserId() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    public void signOut() {
        auth.signOut();
    }

    // ✅ UPDATED METHOD
    public Task<List<BudgetWithProgress>> loadDashboardData() {
        TaskCompletionSource<List<BudgetWithProgress>> tcs = new TaskCompletionSource<>();
        String userId = getCurrentUserId();

        if (userId == null) {
            tcs.setException(new IllegalStateException("User not logged in"));
            return tcs.getTask();
        }
        BudgetsModel budgetsModel = new BudgetsModel();
        ExpenseLogModel expenseLogModel = ExpenseLogModel.getInstance();

        budgetsModel.createSampleBudgetsIfEmpty();
        expenseLogModel.seedIfEmpty();

        db.collection("users").document(userId).collection("budgets").get()
                .addOnSuccessListener(budgetSnapshot -> {
                    List<BudgetWithProgress> resultList = new ArrayList<>();
                    List<Task<?>> perBudgetTasks = new ArrayList<>();

                    for (DocumentSnapshot budgetDoc : budgetSnapshot.getDocuments()) {
                        Budget budget = budgetDoc.toObject(Budget.class);
                        if (budget == null || !budget.isActive()) continue;

                        String budgetId = budgetDoc.getId();

                        // Query related expenses
                        Task<QuerySnapshot> expenseQueryTask = db.collection("users")
                                .document(userId)
                                .collection("expenses")
                                .whereEqualTo("budgetRef", budgetId)
                                .get();

                        Task<Double> sumTask = expenseQueryTask.continueWith(task -> {
                            double sum = 0.0;
                            if (task.isSuccessful() && task.getResult() != null) {
                                for (DocumentSnapshot expDoc : task.getResult().getDocuments()) {
                                    Double amt = expDoc.getDouble("amount");
                                    if (amt != null) sum += amt;
                                }
                            }
                            return sum;
                        });

                        Task<Void> attachTask = sumTask.continueWith(t -> {
                            double spent = t.getResult() != null ? t.getResult() : 0.0;
                            synchronized (resultList) {
                                resultList.add(new BudgetWithProgress(budgetId, budget, spent));
                            }
                            return null;
                        });

                        perBudgetTasks.add(attachTask);
                    }

                    if (perBudgetTasks.isEmpty()) {
                        tcs.setResult(resultList);
                    } else {
                        Tasks.whenAll(perBudgetTasks)
                                .addOnSuccessListener(ignored -> tcs.setResult(resultList))
                                .addOnFailureListener(tcs::setException);
                    }
                })
                .addOnFailureListener(tcs::setException);

        return tcs.getTask();
    }
}
