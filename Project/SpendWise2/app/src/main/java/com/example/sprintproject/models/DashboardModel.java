package com.example.sprintproject.models;
import com.example.sprintproject.objects.Budget;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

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
        db.collection("users").document(userId).collection("budgets").get()
                .addOnSuccessListener(snapshot -> {
                    List<BudgetWithProgress> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Budget budget = doc.toObject(Budget.class);
                        if (budget != null && budget.isActive()) {
                            String budgetId = doc.getId();
                            // Get the actual spent amount from the document
                            double spent =
                                    doc.getDouble("spent") != null ? doc.getDouble("spent") : 0.0;
                            BudgetWithProgress bwp =
                                    new BudgetWithProgress(budgetId, budget, spent);
                            list.add(bwp);
                        }
                    }
                    tcs.setResult(list);
                })
                .addOnFailureListener(tcs::setException);
        return tcs.getTask();
    }

}