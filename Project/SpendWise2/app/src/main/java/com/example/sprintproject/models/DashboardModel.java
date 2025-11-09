package com.example.sprintproject.models;
import com.example.sprintproject.objects.Budget;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.QueryDocumentSnapshot;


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

    public Task<List<BudgetWithProgress>> loadDashboardData() {
        TaskCompletionSource<List<BudgetWithProgress>> tcs = new TaskCompletionSource<>();
        String userId = getCurrentUserId();
        if (userId == null) {
            tcs.setException(new IllegalStateException("User not logged in"));
            return tcs.getTask();
        }

        // 1) Get budgets
        db.collection("users").document(userId).collection("budgets").get()
                .addOnSuccessListener(budgetSnapshot -> {
                    List<BudgetWithProgress> resultList = new ArrayList<>();
                    List<Task<?>> perBudgetTasks = new ArrayList<>();

                    for (DocumentSnapshot budgetDoc : budgetSnapshot.getDocuments()) {
                        Budget budget = budgetDoc.toObject(Budget.class);
                        if (budget == null || !budget.isActive()) continue;

                        String budgetId = budgetDoc.getId();

                        // 2) For this budget, query expenses where budgetId (or budgetRef field name) matches
                        Task<QuerySnapshot> expenseQueryTask = db.collection("users")
                                .document(userId)
                                .collection("expenses")
                                .whereEqualTo("budgetRef", budgetId) // adjust field name if your expense stores it differently
                                .get();

                        // Map the query result into a Task<Double> that completes with the sum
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

                        // Keep a pair: when this sum completes, add a BudgetWithProgress to resultList.
                        Task<Void> attachTask = sumTask.continueWith(t -> {
                            double spent = t.getResult() != null ? t.getResult() : 0.0;
                            synchronized (resultList) {
                                resultList.add(new BudgetWithProgress(budgetId, budget, spent));
                            }
                            return null; // Task<Void>
                        });

                        perBudgetTasks.add(attachTask);
                    }

                    // 3) Wait for all per-budget tasks to finish
                    if (perBudgetTasks.isEmpty()) {
                        // No budgets to process -> return empty list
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