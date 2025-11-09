package com.example.sprintproject.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.sprintproject.R;
import com.example.sprintproject.models.BudgetWithProgress;
import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.views.BudgetsView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class TwoOfThreeDialog extends DialogFragment {
    private BudgetWithProgress budget;

    public TwoOfThreeDialog(BudgetWithProgress budget) {
        this.budget = budget;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_two_of_three, container, false);

        EditText totalBudget = view.findViewById(R.id.totalBudget);
        EditText spentToDate = view.findViewById(R.id.spentToDate);
        EditText remaining = view.findViewById(R.id.remaining);
        Button saveButton = view.findViewById(R.id.save);

        saveButton.setOnClickListener(v -> {
            String totalStr = totalBudget.getText().toString().trim();
            String spentStr = spentToDate.getText().toString().trim();
            String remainingStr = remaining.getText().toString().trim();

            boolean hasTotal = !totalStr.isEmpty();
            boolean hasSpent = !spentStr.isEmpty();
            boolean hasRemaining = !remainingStr.isEmpty();

            int filledCount = (hasTotal ? 1 : 0) + (hasSpent ? 1 : 0) + (hasRemaining ? 1 : 0);

            if (filledCount != 2) {
                Toast.makeText(getContext(),
                        "Please fill exactly two fields to calculate the third.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            double total = hasTotal ? Double.parseDouble(totalStr) : -1;
            double spent = hasSpent ? Double.parseDouble(spentStr) : -1;
            double remain = hasRemaining ? Double.parseDouble(remainingStr) : -1;

            // Use model's built-in logic
            Budget b = budget.getBudget();
            b.twoOfThree(total, spent, remain);

            // Reflect computed values in UI
            totalBudget.setText(String.format("%.2f", b.getTotalAmount()));
            spentToDate.setText(String.format("%.2f", b.getCalculatedSpentToDate()));
            remaining.setText(String.format("%.2f", b.getRemaining()));

            // Persist to Firestore
            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(FirebaseAuth.getInstance().getCurrentUser().getUid())
                    .collection("budgets")
                    .document(budget.getId())
                    .update(
                            "totalAmount", b.getTotalAmount(),
                            "calculatedSpentToDate", b.getCalculatedSpentToDate(),
                            "remaining", b.getRemaining()
                    )
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getContext(), "Budget updated", Toast.LENGTH_SHORT).show();
                        BudgetsView parentFragment = (BudgetsView) getParentFragment();
                        if (parentFragment != null) {
                            parentFragment.getViewModel().refreshBudgets();
                        }
                        dismiss();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "Failed to update budget",
                                Toast.LENGTH_SHORT).show();

                    });
        });


        return view;
    }


}
