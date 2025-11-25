package com.example.sprintproject.views.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.models.BudgetWithProgress;

import java.util.List;

public class BudgetsAdapter extends RecyclerView.Adapter<BudgetsAdapter.BudgetViewHolder> {
    private final OnBudgetClickListener listener;
    private List<BudgetWithProgress> budgets;

    public BudgetsAdapter(List<BudgetWithProgress> budgets, OnBudgetClickListener listener) {
        this.budgets = budgets;
        this.listener = listener;
    }

    public void setBudgets(List<BudgetWithProgress> budgets) {
        this.budgets = budgets;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BudgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_budget, parent, false);
        return new BudgetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetViewHolder holder, int position) {
        BudgetWithProgress budget = budgets.get(position);
        holder.title.setText(budget.getBudget().getTitle());
        holder.amount.setText(String.format("$%.2f", budget.getBudget().getTotalAmount()));

        double fraction = budget.getProgressFraction();
        if (fraction >= 1.0) {
            holder.status.setBackgroundColor(Color.GREEN);
        } else if (fraction > 0.0) {
            holder.status.setBackgroundColor(Color.YELLOW);
        } else {
            holder.status.setBackgroundColor(Color.RED);
        }

        holder.itemView.setOnClickListener(v -> listener.onBudgetClick(budget));
        holder.removeButton.setOnClickListener(v -> listener.onBudgetDelete(budget.getId()));
        holder.twoOfThreeButton.setOnClickListener(v -> listener.onTwoOfThreeClick(budget));

    }

    @Override
    public int getItemCount() {
        return budgets != null ? budgets.size() : 0;
    }

    public interface OnBudgetClickListener {
        void onBudgetClick(BudgetWithProgress budget);

        void onBudgetDelete(String budgetId);

        void onTwoOfThreeClick(BudgetWithProgress budget);
    }

    static class BudgetViewHolder extends RecyclerView.ViewHolder {
        private TextView title;
        private TextView amount;
        private View status;
        private View removeButton;
        private View twoOfThreeButton;

        public BudgetViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.budgetTitle);
            amount = itemView.findViewById(R.id.budgetAmount);
            status = itemView.findViewById(R.id.statusIndicator);
            removeButton = itemView.findViewById(R.id.removeBudgetButton);
            twoOfThreeButton = itemView.findViewById(R.id.twoOfThreeButton);
        }
    }
}