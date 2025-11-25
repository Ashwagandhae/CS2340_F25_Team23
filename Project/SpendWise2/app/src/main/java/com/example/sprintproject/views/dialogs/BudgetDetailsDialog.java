package com.example.sprintproject.views.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.fragment.app.DialogFragment;

import com.example.sprintproject.R;
import com.example.sprintproject.models.BudgetWithProgress;
import com.example.sprintproject.models.objects.Budget;

import java.text.SimpleDateFormat;

public class BudgetDetailsDialog extends DialogFragment {

    private final BudgetWithProgress budgetWithProgress;

    public BudgetDetailsDialog(BudgetWithProgress budgetWithProgress) {
        this.budgetWithProgress = budgetWithProgress;
    }


    @Override
    public View onCreateView(
        LayoutInflater inflater,
        ViewGroup container,
        Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.dialog_budget_details, container, false);


        view.setBackgroundResource(R.color.colorSurface);

        TextView title = view.findViewById(R.id.budgetTitle);
        TextView amount = view.findViewById(R.id.budgetAmount);
        TextView category = view.findViewById(R.id.budgetCategory);
        TextView frequency = view.findViewById(R.id.budgetFrequency);
        TextView startDate = view.findViewById(R.id.budgetStartDate);
        TextView totalSpent = view.findViewById(R.id.budgetTotalSpent);
        TextView surplus = view.findViewById(R.id.budgetSurplus);
        ProgressBar progress = view.findViewById(R.id.budgetProgress);
        Button close = view.findViewById(R.id.closeBudgetDialog);

        Budget budget = budgetWithProgress.getBudget();

        title.setText(budget.getTitle());
        amount.setText(String.format("Total: $%.2f", budget.getTotalAmount()));
        category.setText("Category: " + budget.getCategory().name());
        frequency.setText("Frequency: " + budget.getFrequency().name());
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
        startDate.setText("Start Date: " + sdf.format(budget.getStartDate()));


        double progressFraction = budgetWithProgress.getProgressFraction();
        double spent = budgetWithProgress.getTotalSpent();
        double surplusAmount = budgetWithProgress.getSurplus();

        totalSpent.setText(String.format("Spent: $%.2f", spent));
        progress.setProgress((int) (progressFraction * 100));

        if (surplusAmount >= 0) {
            surplus.setText(String.format("Surplus: $%.2f", surplusAmount));
        } else {
            surplus.setText(String.format("Over by: $%.2f", -surplusAmount));
        }

        close.setOnClickListener(v -> dismiss());

        return view;
    }
}
