package com.example.sprintproject.repository;

import com.example.sprintproject.models.ExpenseLogModel;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.*;

public class FirestoreRepository {
    private static volatile FirestoreRepository INSTANCE;

    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    private FirestoreRepository() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    public static FirestoreRepository getInstance() {
        if (INSTANCE == null) {
            synchronized (FirestoreRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new FirestoreRepository();
                }
            }
        }
        return INSTANCE;
    }

    private String uid() {
        FirebaseUser u = auth.getCurrentUser();
        if (u == null) throw new IllegalStateException("User not logged in");
        return u.getUid();
    }

    private CollectionReference expensesRef() {
        return db.collection("users").document(uid()).collection("expenses");
    }
    private CollectionReference budgetsRef() {
        return db.collection("users").document(uid()).collection("budgets");
    }

    // ---- Expenses ----
    public LiveData<List<ExpenseLogModel>> listExpenses() {
        MutableLiveData<List<ExpenseLogModel>> live = new MutableLiveData<>();
        expensesRef().orderBy("date", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, err) -> {
                    if (err != null || snap == null) { live.setValue(Collections.emptyList()); return; }
                    List<ExpenseLogModel> items = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        ExpenseLogModel e = d.toObject(ExpenseLogModel.class);
                        if (e != null) { e.setId(d.getId()); items.add(e); }
                    }
                    live.setValue(items);
                });
        return live;
    }

    public Task<DocumentReference> addExpense(ExpenseLogModel e) {
        if (e.getDate() == null) e.setDate(new Date());
        return expensesRef().add(e);
    }

    // ---- Seed if empty (call after login) ----
    public Task<Void> seedIfEmpty() {
        TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();
        Tasks.whenAllSuccess(
                expensesRef().limit(1).get()
        ).addOnSuccessListener(results -> {
            QuerySnapshot expSnap = (QuerySnapshot) results.get(0);
            if (!expSnap.isEmpty()) {
                tcs.setResult(null); return;
            }
            WriteBatch batch = db.batch();
            if (expSnap.isEmpty()) {
                ExpenseLogModel e1 = ExpenseLogModel.sample("Lunch", 12.5, "Food", daysAgo(1));
                ExpenseLogModel e2 = ExpenseLogModel.sample("MARTA", 2.5, "Transport", daysAgo(2));
                batch.set(expensesRef().document(), e1);
                batch.set(expensesRef().document(), e2);
            }
            batch.commit().addOnSuccessListener(_v -> tcs.setResult(null))
                    .addOnFailureListener(tcs::setException);
        }).addOnFailureListener(tcs::setException);
        return tcs.getTask();
    }

    // Helpers to create Date objects for seeding…
    private static Date daysAgo(int n) { Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_YEAR, -n); return c.getTime(); }
    private static Date firstDayOfThisWeek() { Calendar c = Calendar.getInstance(); c.set(Calendar.DAY_OF_WEEK, c.getFirstDayOfWeek()); return c.getTime(); }
    private static Date firstDayOfThisMonth() { Calendar c = Calendar.getInstance(); c.set(Calendar.DAY_OF_MONTH, 1); return c.getTime(); }
}


